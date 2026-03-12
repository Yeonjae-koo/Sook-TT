import requests

def get_total_movie_count(api_key, watch_provider_id):
    base_url = "https://api.themoviedb.org/3/discover/movie"
    params = {
        "api_key": api_key,
        "language": "ko-KR",
        "include_adult": True,
        "region": "KR",
        "watch_region": "KR",
        "with_watch_providers": watch_provider_id
    }
    total_count = 0
    page = 1

    while True:
        response = requests.get(base_url, params=params)
        data = response.json()

        # 'total_results' 키가 존재하는 경우에만 값을 더함
        if 'total_results' in data:
            total_count += data['total_results']
        else:
            print(f"페이지 {page}에서 'total_results' 키를 찾을 수 없습니다.")

        page += 1

        # 'total_pages' 키가 존재하고, 현재 페이지가 총 페이지 수보다 작은 경우에만 반복
        if 'total_pages' in data and page <= data['total_pages']:
            params['page'] = page
        else:
            break

    return total_count

api_key = "30128efc2c043a3d07d226edd574fe38"
watch_provider_id = 356
total_movies = get_total_movie_count(api_key, watch_provider_id)
print(f"with_watch_providers={watch_provider_id}인 영화의 총 개수: {total_movies}")