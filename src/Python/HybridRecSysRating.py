from flask import Flask, request, jsonify
import numpy as np
import pandas as pd
from scipy.sparse import csr_matrix
from scipy.sparse.linalg import svds
from sqlalchemy import create_engine
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import CountVectorizer
from sklearn.metrics.pairwise import cosine_similarity
from sklearn.metrics import mean_squared_error

app = Flask(__name__)

# 데이터베이스 연결 설정
username = 'admin'
password = 'Moviely2024!'
host = 'moviely-db.cv48qgwiaofm.ap-northeast-2.rds.amazonaws.com'
database = 'Moviely'
engine = create_engine(f'mysql+mysqlconnector://{username}:{password}@{host}/{database}')

# 영화 데이터 로드
df_movies = pd.read_sql("SELECT movie_id, title, genre, release_date, vote_average, vote_count, popularity FROM movie", engine)

# 사용자 평점 데이터 로드
df_user_ratings = pd.read_sql("SELECT rating, user_id, movie_id FROM user_rating", engine)

# 중복 평점을 평균으로 처리
df_user_ratings = df_user_ratings.groupby(['user_id', 'movie_id']).rating.mean().reset_index()

# 데이터 전처리: Pivot Table 생성
df_user_movie_ratings = df_user_ratings.pivot(index='user_id', columns='movie_id', values='rating').fillna(0)

# Train-Test Split
train_data, test_data = train_test_split(df_user_ratings, test_size=0.2, random_state=42)

# 학습 데이터로 Pivot Table 생성
train_user_movie_ratings = train_data.pivot(index='user_id', columns='movie_id', values='rating').fillna(0)

# 테스트 데이터로 실제 평점 추출
test_user_movie_ratings = test_data.pivot(index='user_id', columns='movie_id', values='rating').fillna(0)

# SVD 행렬 분해
U, sigma, Vt = svds(csr_matrix(train_user_movie_ratings), k=4)
sigma = np.diag(sigma)
svd_user_predicted_ratings = np.dot(np.dot(U, sigma), Vt) + train_user_movie_ratings.mean(axis=1).values[:, None]
df_svd_preds = pd.DataFrame(svd_user_predicted_ratings, index=train_user_movie_ratings.index, columns=train_user_movie_ratings.columns)

# 가중 평점 계산 (10점 만점을 5점 만점으로 변환)
df_movies['vote_average'] = df_movies['vote_average'] / 2
m = df_movies['vote_count'].quantile(0.9)
C = df_movies['vote_average'].mean()
df_movies['weighted_average'] = ((df_movies['vote_count'] * df_movies['vote_average']) + (m * C)) / (df_movies['vote_count'] + m)

# CountVectorizer 적용
genre_vectorizer = CountVectorizer(min_df=1, ngram_range=(1, 2))
genre_matrix = genre_vectorizer.fit_transform(df_movies['genre'].fillna(''))
title_vectorizer = CountVectorizer(min_df=1, ngram_range=(1, 2))
title_matrix = title_vectorizer.fit_transform(df_movies['title'])

# Cosine 유사도 계산
genre_similarity = cosine_similarity(genre_matrix, genre_matrix)
title_similarity = cosine_similarity(title_matrix, title_matrix)
hybrid_similarity = (genre_similarity + title_similarity) / 2

def hybrid_recommend_movies(user_id, top_n=10, content_weight=0.75, svd_weight=0.25):
    if user_id not in train_user_movie_ratings.index:
        print(f"No data available for user_id {user_id}")
        return None

    try:
        rated_movies = train_data[train_data['user_id'] == user_id]['movie_id'].tolist()
        svd_scores = df_svd_preds.loc[user_id]
        content_scores = hybrid_similarity[:, df_movies.index.get_loc(user_id)]  # Access correct user index

        df_movies['SVD_Predictions'] = df_movies['movie_id'].apply(
            lambda x: svd_scores[x] if x in svd_scores.index else np.nan)
        df_movies['Content_Scores'] = content_scores

        df_movies['Hybrid_Score'] = df_movies['SVD_Predictions'] * svd_weight + df_movies['Content_Scores'] * content_weight
        recommendations = df_movies[~df_movies['movie_id'].isin(rated_movies)].dropna(subset=['Hybrid_Score'])
        recommendations = recommendations.sort_values('Hybrid_Score', ascending=False).head(top_n)

        return recommendations[['movie_id', 'title', 'genre', 'release_date', 'weighted_average', 'Hybrid_Score']]
    except Exception as e:
        print(f"An error occurred: {e}")
        return None

# RMSE 계산 함수
def calculate_rmse(predictions, actuals):
    mse = mean_squared_error(actuals, predictions)
    rmse = np.sqrt(mse)
    return rmse

# 테스트 데이터로 예측 평점 추출
def get_predicted_ratings(user_id, movie_id):
    try:
        return df_svd_preds.loc[user_id, movie_id]
    except KeyError:
        return 0  # 예측할 수 없는 경우 0으로 반환

test_data['predicted_rating'] = test_data.apply(lambda row: get_predicted_ratings(row['user_id'], row['movie_id']), axis=1)

# RMSE 계산
rmse = calculate_rmse(test_data['predicted_rating'], test_data['rating'])
print(f"RMSE: {rmse}")

# Precision at K 계산 함수
def precision_at_k(user_id, top_n=10):
    relevant_items = test_data[test_data['user_id'] == user_id]['movie_id'].tolist()
    recommendations = hybrid_recommend_movies(user_id, top_n=top_n)
    if recommendations is not None:
        recommended_items = recommendations['movie_id'].tolist()
        hits = len(set(recommended_items) & set(relevant_items))
        precision = hits / top_n
        return precision
    return 0

# 각 사용자에 대해 Precision at K 계산
precision_scores = [precision_at_k(user_id, top_n=10) for user_id in test_data['user_id'].unique()]
average_precision = np.mean(precision_scores)
print(f"Average Precision at 10: {average_precision}")

@app.route('/recommend', methods=['POST'])
def recommend():
    data = request.get_json()
    user_id = data['user_id']
    recommendations = hybrid_recommend_movies(user_id)
    if recommendations is not None:
        return jsonify(recommendations.to_dict(orient='records'))
    else:
        return jsonify({"error": "No recommendations available."})

if __name__ == '__main__':
    app.run(debug=True)