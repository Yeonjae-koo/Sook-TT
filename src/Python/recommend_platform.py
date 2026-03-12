import pandas as pd
from sqlalchemy import create_engine
from mysql import connector

# 데이터베이스 연결 설정
username = 'admin'
password = 'Moviely2024!'
host = 'moviely-db.cv48qgwiaofm.ap-northeast-2.rds.amazonaws.com'
database = 'Moviely'
engine = create_engine(f'mysql+mysqlconnector://{username}:{password}@{host}/{database}')

# 영화 데이터 로드
movies_df = pd.read_sql("SELECT movie_id, title, genre, release_date, vote_average, vote_count, popularity, flatrate FROM movie", engine)

# 사용자 평점 데이터 로드
ratings_df = pd.read_sql("SELECT rating, user_id, movie_id FROM user_rating", engine)
users_df = pd.read_sql("SELECT id FROM user", engine)
watched_list_df = pd.read_sql("SELECT movie_id, user_id, watched_list_id FROM watched_list", engine)
wish_list_df = pd.read_sql("SELECT movie_id, user_id, wish_list_id FROM wish_list", engine)

# 2. 사용자 선호 장르 분석
user_genre_preferences = ratings_df.merge(movies_df, on='movie_id')
user_genre_preferences['genre'] = user_genre_preferences['genre'].str.split(',')

# 사용자별로 가장 많이 본 장르 계산
user_genre_count = user_genre_preferences.explode('genre').groupby(['user_id', 'genre']).size().reset_index(name='counts')
top_genres = user_genre_count.loc[user_genre_count.groupby('user_id')['counts'].idxmax()]

# 3. 플랫폼 선호도 분석
platform_preferences = ratings_df.merge(movies_df, on='movie_id')
platform_preferences['flatrate'] = platform_preferences['flatrate'].str.split(',')

# 사용자가 가장 많이 시청한 플랫폼 계산
user_platform_count = platform_preferences.explode('flatrate').groupby(['user_id', 'flatrate']).size().reset_index(name='counts')
top_platforms = user_platform_count.loc[user_platform_count.groupby('user_id')['counts'].idxmax()]

# 4. 최종 추천 알고리즘
def recommend_platform(user_id):
    # 예외 처리: 해당 사용자가 없을 경우
    if user_id not in top_genres['user_id'].values or user_id not in top_platforms['user_id'].values:
        return {'error': '해당 사용자를 찾을 수 없습니다.'}

    top_genre = top_genres[top_genres['user_id'] == user_id]['genre'].values[0]
    top_platform = top_platforms[top_platforms['user_id'] == user_id]['flatrate'].values[0]

    return {
        '추천 장르': top_genre,
        '추천 플랫폼': top_platform
    }

# 예시 사용자에 대한 추천
recommendation = recommend_platform(user_id=39)
print(recommendation)