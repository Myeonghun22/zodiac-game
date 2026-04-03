using UnityEngine;
using UnityEngine.UI;
using TMPro;
using ZodiacGame.Network;
using ZodiacGame.Core;

namespace ZodiacGame.UI
{
    public class TitleUI : MonoBehaviour
    {
        [Header("UI References")]
        [SerializeField] private Button guestLoginButton;
        [SerializeField] private Button googleLoginButton;
        [SerializeField] private TextMeshProUGUI statusText;
        [SerializeField] private GameObject loadingPanel;

        private void Start()
        {
            loadingPanel.SetActive(false);
            guestLoginButton.onClick.AddListener(OnGuestLogin);
            if (googleLoginButton != null)
                googleLoginButton.onClick.AddListener(OnGoogleLogin);
        }

        private void OnGuestLogin()
        {
            SetLoading(true);
            statusText.text = "접속 중...";

            ApiClient.Instance.GuestLogin(success =>
            {
                SetLoading(false);
                if (success)
                {
                    statusText.text = "로그인 성공!";
                    // 홈 데이터 로드 후 메인 화면으로
                    GameManager.Instance.RefreshHomeData(() =>
                    {
                        GameManager.Instance.GoToMain();
                    });
                }
                else
                {
                    statusText.text = "로그인 실패. 다시 시도해주세요.";
                }
            });
        }

        private void OnGoogleLogin()
        {
            statusText.text = "Google 로그인은 준비 중입니다.";
        }

        private void SetLoading(bool isLoading)
        {
            loadingPanel.SetActive(isLoading);
            guestLoginButton.interactable = !isLoading;
        }
    }
}
