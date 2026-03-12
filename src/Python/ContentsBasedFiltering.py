import numpy as np
import pandas as pd
from sklearn.feature_extraction.text import CountVectorizer
from sklearn.metrics.pairwise import cosine_similarity
from sqlalchemy import create_engine

# 데이터베이스 연결 설정
username = 'admin'
password = 'Moviely2024!'
host = 'moviely-db.cv48qgwiaofm.ap-northeast-2.rds.amazonaws.com'
database = 'Moviely'
engine = create_engine(f'mysql+mysqlconnector://{username}:{password}@{host}/{database}')

# 영화 데이터 로드
query_movies = """
SELECT movie_id, title, genre, release_date, vote_average, vote_count, popularity
FROM movie
"""
df_movies = pd.read_sql(query_movies, engine)

# 가중 평점 계산
percentile = 0.9
m = df_movies['vote_count'].quantile(percentile)
C = df_movies['vote_average'].mean()
df_movies['weighted_average'] = ((df_movies['vote_count'] * df_movies['vote_average']) + (m * C)) / (
            df_movies['vote_count'] + m)

# 장르와 제목에 대한 CountVectorizer 적용
count_vector_genre = CountVectorizer(min_df=1, ngram_range=(1, 2))
genre_matrix = count_vector_genre.fit_transform(df_movies['genre'].fillna(''))  # NaN 처리
count_vector_title = CountVectorizer(min_df=1, ngram_range=(1, 2))
title_matrix = count_vector_title.fit_transform(df_movies['title'])

# Cosine Similarity 계산
genre_similarity = cosine_similarity(genre_matrix, genre_matrix)
title_similarity = cosine_similarity(title_matrix, title_matrix)

# 하이브리드 유사도 계산 (예: 평균을 사용)
hybrid_similarity = (genre_similarity + title_similarity) / 2

# 입력한 영화와 유사한 영화를 반환하는 함수
def find_similar_movies(movies, similarity, movie_id, top_n=10):
    try:
        movie_index = movies[movies['movie_id'] == int(movie_id)].index[0]
        similarities = similarity[movie_index].reshape(-1)
        movies['similarity'] = similarities

        sorted_movies = movies.sort_values(by=['similarity', 'weighted_average'], ascending=[False, False])
        sorted_movies = sorted_movies[sorted_movies['movie_id'] != int(movie_id)]

        return sorted_movies.head(top_n)
    except IndexError:
        print(f"No movie found with ID {movie_id}")
        return None
    except ValueError:
        print(f"Invalid movie ID: {movie_id}. Please check the movie ID.")
        return None

# 영화 ID를 기반으로 유사한 영화 찾기
similar_genre_movies1 = find_similar_movies(df_movies, hybrid_similarity, 569094, top_n=10)
if similar_genre_movies1 is not None:
    print(similar_genre_movies1[['movie_id', 'title', 'genre', 'release_date', 'weighted_average', 'similarity']])