using UnityEngine;
using UnityEngine.SceneManagement;
using ZodiacGame.Network;

namespace ZodiacGame.Core
{
    public class GameManager : MonoBehaviour
    {
        public static GameManager Instance { get; private set; }

        public HomeData CurrentHomeData { get; set; }
        public long CurrentStageId { get; set; } = 1;

        private void Awake()
        {
            if (Instance != null) { Destroy(gameObject); return; }
            Instance = this;
            DontDestroyOnLoad(gameObject);
        }

        public void GoToMain()
        {
            SceneManager.LoadScene("Main");
        }

        public void GoToBattle()
        {
            SceneManager.LoadScene("Battle");
        }

        public void GoToGacha()
        {
            SceneManager.LoadScene("Gacha");
        }

        public void GoToTitle()
        {
            SceneManager.LoadScene("Title");
        }

        public void RefreshHomeData(System.Action callback = null)
        {
            ApiClient.Instance.GetHome(data =>
            {
                CurrentHomeData = data;
                callback?.Invoke();
            });
        }
    }
}
