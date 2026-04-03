using System;
using System.Collections;
using System.Text;
using UnityEngine;
using UnityEngine.Networking;

namespace ZodiacGame.Network
{
    public class ApiClient : MonoBehaviour
    {
        public static ApiClient Instance { get; private set; }

        private const string BASE_URL = "http://localhost:8080/api/v1";
        private string _accessToken;
        private string _refreshToken;
        private long _userId;

        public long UserId => _userId;
        public bool IsLoggedIn => !string.IsNullOrEmpty(_accessToken);

        private void Awake()
        {
            if (Instance != null) { Destroy(gameObject); return; }
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }

        // ── 인증 ──
        public void GuestLogin(Action<bool> callback)
        {
            StartCoroutine(Post("/auth/guest", "{}", false, (success, json) =>
            {
                if (success)
                {
                    var resp = JsonUtility.FromJson<ApiResponse<LoginData>>(json);
                    _accessToken = resp.data.access_token;
                    _refreshToken = resp.data.refresh_token;
                    _userId = resp.data.user_id;
                    PlayerPrefs.SetString("access_token", _accessToken);
                    PlayerPrefs.SetString("refresh_token", _refreshToken);
                    PlayerPrefs.SetString("user_id", _userId.ToString());
                    Debug.Log($"[Login] userId={_userId}, newUser={resp.data.is_new_user}");
                }
                callback?.Invoke(success);
            }));
        }

        // ── GET 요청 ──
        public void Get(string endpoint, Action<bool, string> callback)
        {
            StartCoroutine(GetCoroutine(endpoint, callback));
        }

        private IEnumerator GetCoroutine(string endpoint, Action<bool, string> callback)
        {
            using var req = UnityWebRequest.Get(BASE_URL + endpoint);
            if (IsLoggedIn) req.SetRequestHeader("Authorization", "Bearer " + _accessToken);
            yield return req.SendWebRequest();

            bool ok = req.result == UnityWebRequest.Result.Success;
            callback?.Invoke(ok, req.downloadHandler.text);
            if (!ok) Debug.LogWarning($"[GET] {endpoint} -> {req.responseCode}: {req.downloadHandler.text}");
        }

        // ── POST 요청 ──
        public void Post(string endpoint, string jsonBody, Action<bool, string> callback)
        {
            StartCoroutine(Post(endpoint, jsonBody, true, callback));
        }

        private IEnumerator Post(string endpoint, string jsonBody, bool auth, Action<bool, string> callback)
        {
            using var req = new UnityWebRequest(BASE_URL + endpoint, "POST");
            byte[] bodyBytes = Encoding.UTF8.GetBytes(jsonBody);
            req.uploadHandler = new UploadHandlerRaw(bodyBytes);
            req.downloadHandler = new DownloadHandlerBuffer();
            req.SetRequestHeader("Content-Type", "application/json");
            if (auth && IsLoggedIn) req.SetRequestHeader("Authorization", "Bearer " + _accessToken);
            yield return req.SendWebRequest();

            bool ok = req.result == UnityWebRequest.Result.Success;
            callback?.Invoke(ok, req.downloadHandler.text);
            if (!ok) Debug.LogWarning($"[POST] {endpoint} -> {req.responseCode}: {req.downloadHandler.text}");
        }

        // ── 편의 메서드 ──
        public void GetHome(Action<HomeData> callback)
        {
            Get("/home", (ok, json) =>
            {
                if (ok) callback?.Invoke(JsonUtility.FromJson<ApiResponse<HomeData>>(json).data);
                else callback?.Invoke(null);
            });
        }

        public void PullGacha(int bannerId, string pullType, Action<GachaPullResult> callback)
        {
            string body = $"{{\"banner_id\":{bannerId},\"pull_type\":\"{pullType}\"}}";
            Post("/gacha/pull", body, (ok, json) =>
            {
                if (ok) callback?.Invoke(JsonUtility.FromJson<ApiResponse<GachaPullResult>>(json).data);
                else callback?.Invoke(null);
            });
        }

        public void StartBattle(long stageId, Action<BattleResult> callback)
        {
            string body = $"{{\"stage_id\":{stageId}}}";
            Post("/stages/battle", body, (ok, json) =>
            {
                if (ok) callback?.Invoke(JsonUtility.FromJson<ApiResponse<BattleResult>>(json).data);
                else callback?.Invoke(null);
            });
        }

        public void GetCharacters(Action<CharacterListData> callback)
        {
            Get("/characters", (ok, json) =>
            {
                if (ok) callback?.Invoke(JsonUtility.FromJson<ApiResponse<CharacterListData>>(json).data);
                else callback?.Invoke(null);
            });
        }

        public void ClaimIdleReward(Action<bool, string> callback)
        {
            Post("/idle-rewards/claim", "{}", callback);
        }
    }

    // PlayerPrefs long 확장
    public static class PlayerPrefsExtension
    {
        public static void SetLong(this PlayerPrefs _, string key, long value)
        {
            PlayerPrefs.SetString(key, value.ToString());
        }
        public static long GetLong(string key, long defaultValue = 0)
        {
            string s = PlayerPrefs.GetString(key, defaultValue.ToString());
            return long.TryParse(s, out long v) ? v : defaultValue;
        }
    }
}
