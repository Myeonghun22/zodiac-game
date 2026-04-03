using System.Collections;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.UI;
using TMPro;
using ZodiacGame.Network;
using ZodiacGame.Core;

namespace ZodiacGame.UI
{
    public class BattleUI : MonoBehaviour
    {
        [Header("스테이지 정보")]
        [SerializeField] private TextMeshProUGUI stageNameText;
        [SerializeField] private TextMeshProUGUI powerCompareText;

        [Header("전투 연출")]
        [SerializeField] private Slider enemyHpBar;
        [SerializeField] private TextMeshProUGUI turnText;
        [SerializeField] private TextMeshProUGUI battleLogText;
        [SerializeField] private Button startBattleButton;
        [SerializeField] private Button autoSpeedButton;

        [Header("결과")]
        [SerializeField] private GameObject resultPanel;
        [SerializeField] private TextMeshProUGUI resultTitleText;
        [SerializeField] private TextMeshProUGUI rewardText;
        [SerializeField] private Button nextStageButton;
        [SerializeField] private Button backButton;

        [Header("설정")]
        [SerializeField] private float turnDelay = 0.8f;

        private long currentStageId;
        private float battleSpeed = 1f;

        private void Start()
        {
            resultPanel.SetActive(false);
            currentStageId = GameManager.Instance.CurrentStageId;

            stageNameText.text = $"스테이지 {currentStageId}";
            battleLogText.text = "전투 준비 중...";

            startBattleButton.onClick.AddListener(OnStartBattle);
            autoSpeedButton.onClick.AddListener(ToggleSpeed);
            nextStageButton.onClick.AddListener(OnNextStage);
            backButton.onClick.AddListener(() => GameManager.Instance.GoToMain());
        }

        private void OnStartBattle()
        {
            startBattleButton.interactable = false;
            battleLogText.text = "전투 시작!";

            ApiClient.Instance.StartBattle(currentStageId, result =>
            {
                if (result != null)
                {
                    powerCompareText.text = $"전투력 {result.team_power:N0} vs {result.recommended_power:N0}";
                    StartCoroutine(PlayBattleAnimation(result));
                }
                else
                {
                    battleLogText.text = "전투 실패! 캐릭터를 확인해주세요.";
                    startBattleButton.interactable = true;
                }
            });
        }

        private IEnumerator PlayBattleAnimation(BattleResult result)
        {
            enemyHpBar.value = 1f;
            int totalTurns = result.total_turns;

            if (result.turn_logs != null)
            {
                for (int i = 0; i < result.turn_logs.Count; i++)
                {
                    var log = result.turn_logs[i];
                    turnText.text = $"Turn {log.turn}";

                    string critMark = log.is_critical ? " <color=red>치명타!</color>" : "";
                    battleLogText.text = $"{log.actor_name}: {log.action} ({log.damage:N0}){critMark}";

                    // HP바 감소 연출
                    float progress = (float)(i + 1) / result.turn_logs.Count;
                    if (result.victory)
                        enemyHpBar.value = Mathf.Lerp(1f, 0f, progress);

                    yield return new WaitForSeconds(turnDelay / battleSpeed);
                }
            }

            // 결과 표시
            yield return new WaitForSeconds(0.5f);
            ShowResult(result);
        }

        private void ShowResult(BattleResult result)
        {
            resultPanel.SetActive(true);

            if (result.victory)
            {
                resultTitleText.text = "<color=yellow>승리!</color>";
                resultTitleText.fontSize = 48;

                string rewards = "";
                if (result.rewards != null)
                {
                    foreach (var r in result.rewards)
                        rewards += $"{r.type}: {r.amount:N0}\n";
                }
                rewardText.text = rewards;
                nextStageButton.gameObject.SetActive(true);

                // 스테이지 진행
                GameManager.Instance.CurrentStageId = currentStageId + 1;
            }
            else
            {
                resultTitleText.text = "<color=red>패배</color>";
                rewardText.text = "캐릭터를 강화하고 다시 도전하세요!";
                nextStageButton.gameObject.SetActive(false);
            }
        }

        private void OnNextStage()
        {
            currentStageId = GameManager.Instance.CurrentStageId;
            stageNameText.text = $"스테이지 {currentStageId}";
            resultPanel.SetActive(false);
            startBattleButton.interactable = true;
            battleLogText.text = "전투 준비 중...";
        }

        private void ToggleSpeed()
        {
            battleSpeed = battleSpeed >= 2f ? 1f : battleSpeed + 0.5f;
            autoSpeedButton.GetComponentInChildren<TextMeshProUGUI>().text = $"x{battleSpeed:F1}";
        }
    }
}
