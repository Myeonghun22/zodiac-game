using UnityEngine;
using UnityEngine.UI;
using TMPro;
using ZodiacGame.Network;
using ZodiacGame.Core;

namespace ZodiacGame.UI
{
    public class MainHomeUI : MonoBehaviour
    {
        [Header("프로필")]
        [SerializeField] private TextMeshProUGUI nicknameText;
        [SerializeField] private TextMeshProUGUI levelText;
        [SerializeField] private TextMeshProUGUI powerText;

        [Header("재화")]
        [SerializeField] private TextMeshProUGUI goldText;
        [SerializeField] private TextMeshProUGUI gemText;

        [Header("방치 보상")]
        [SerializeField] private TextMeshProUGUI idleTimeText;
        [SerializeField] private Button claimIdleButton;

        [Header("네비게이션")]
        [SerializeField] private Button battleButton;
        [SerializeField] private Button gachaButton;
        [SerializeField] private Button characterButton;

        [Header("기타")]
        [SerializeField] private TextMeshProUGUI mailBadgeText;

        private void Start()
        {
            claimIdleButton.onClick.AddListener(OnClaimIdle);
            battleButton.onClick.AddListener(() => GameManager.Instance.GoToBattle());
            gachaButton.onClick.AddListener(() => GameManager.Instance.GoToGacha());

            RefreshUI();
        }

        private void RefreshUI()
        {
            GameManager.Instance.RefreshHomeData(() =>
            {
                var home = GameManager.Instance.CurrentHomeData;
                if (home == null) return;

                // 프로필
                nicknameText.text = home.profile.nickname;
                levelText.text = $"Lv.{home.profile.level}";
                powerText.text = $"전투력 {home.profile.main_team_power:N0}";

                // 재화
                goldText.text = FormatNumber(home.currency.gold);
                gemText.text = FormatNumber(home.currency.gem);

                // 방치 보상
                int mins = home.idle_reward.accumulated_minutes;
                int hours = mins / 60;
                int remainMins = mins % 60;
                idleTimeText.text = $"{hours}시간 {remainMins}분 누적";

                // 우편
                if (mailBadgeText != null)
                    mailBadgeText.text = home.unread_mail_count > 0 
                        ? home.unread_mail_count.ToString() : "";
            });
        }

        private void OnClaimIdle()
        {
            claimIdleButton.interactable = false;
            ApiClient.Instance.ClaimIdleReward((success, json) =>
            {
                claimIdleButton.interactable = true;
                if (success)
                {
                    Debug.Log("[Idle] 보상 수령 완료");
                    RefreshUI();
                }
            });
        }

        private string FormatNumber(long num)
        {
            if (num >= 1000000) return $"{num / 1000000f:F1}M";
            if (num >= 1000) return $"{num / 1000f:F1}K";
            return num.ToString();
        }
    }
}
