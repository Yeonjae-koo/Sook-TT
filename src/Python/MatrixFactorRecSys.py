import numpy as np
import pandas as pd
from scipy.sparse.linalg import svds
from sqlalchemy import create_engine

# MySQL 데이터베이스 연결 설정
username = 'admin'
password = 'Moviely2024!'
host = 'moviely-db.cv48qgwiaofm.ap-northeast-2.rds.amazonaws.com'
database = 'Moviely'
engine = create_engine(f'mysql+mysqlconnector://{username}:{password}@{host}/{database}')

# 모든 사용자 평점 데이터 로드
query_user_ratings = """
SELECT rating, user_id, movie_id
FROM user_rating
"""
df_user_ratings = pd.read_sql(query_user_ratings, engine)

# 중복 평점 처리: 같은 user_id와 movie_id 조합의 평점을 평균으로 계산
df_user_ratings = df_user_ratings.groupby(['user_id', 'movie_id']).rating.mean().reset_index()

# 모든 영화 정보 로드
query_movies = """
SELECT movie_id, title, genre, release_date, vote_average, vote_count, popularity
FROM movie
"""
df_movies = pd.read_sql(query_movies, engine)

# Pivot table 생성
df_user_movie_ratings = df_user_ratings.pivot(
    index='user_id',
    columns='movie_id',
    values='rating'
).fillna(0)

matrix = df_user_movie_ratings.to_numpy()

user_ratings_mean = np.mean(matrix, axis=1)
matrix_user_mean = matrix - user_ratings_mean.reshape(-1, 1)

U, sigma, Vt = svds(matrix_user_mean, k=3)

sigma = np.diag(sigma)

svd_user_predicted_ratings = -(np.dot(np.dot(U, sigma), Vt) + user_ratings_mean.reshape(-1, 1))
df_svd_preds = pd.DataFrame(svd_user_predicted_ratings, columns=df_user_movie_ratings.columns)

def recommend_movies(df_svd_preds, user_id, ori_movies_df, ori_ratings_df, num_recommendations=5):
    user_id_to_index = {uid: idx for idx, uid in enumerate(ori_ratings_df['user_id'].unique())}
    user_idx = user_id_to_index.get(user_id)
    if user_idx is None:
        print(f"No data available for user_id {user_id}")
        return None

    sorted_user_predictions = df_svd_preds.iloc[user_idx].sort_values(ascending=False)
    user_data = ori_ratings_df[ori_ratings_df.user_id == user_id]
    recommendations = ori_movies_df[~ori_movies_df['movie_id'].isin(user_data['movie_id'])]
    recommendations = recommendations.merge(pd.DataFrame(sorted_user_predictions).reset_index(), on='movie_id')
    recommendations = recommendations.rename(columns={user_idx: 'Predictions'}).sort_values('Predictions', ascending=False).iloc[:num_recommendations, :]

    return recommendations

# 추천 시도
predictions = recommend_movies(df_svd_preds, 5, df_movies, df_user_ratings, 10)
if predictions is not None:
    print(predictions)
else:
    print("No recommendations available.")