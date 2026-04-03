using System.Collections;
using System.Collections.Generic;
using UnityEngine;
using UnityEngine.UI;
using TMPro;
using ZodiacGame.Network;
using ZodiacGame.Core;

namespace ZodiacGame.UI
{
    public class GachaUI : MonoBehaviour
    {
        [Header("배너")]
        [SerializeField] private TextMeshProUGUI bannerNameText;
        [SerializeField] private TextMeshProUGUI pityText;
        [SerializeField] private TextMeshProUGUI gemText;

        [Header("소환 버튼")]
        [SerializeField] private Button pullOneButton;
        [SerializeField] private Button pullTenButton;
        [SerializeField] private Button backButton;

        [Header("결과 표시")]
        [SerializeField] private GameObject resultPanel;
        [SerializeField] private Transform cardContainer;
        [SerializeField] private GameObject cardPrefab; // 소환 카드 프리팹
        [SerializeField] private Button confirmButton;

        [Header("연출")]
        [SerializeField] private GameObject pullEffectSSR;
        [SerializeField] private GameObject pullEffectSR;
        [SerializeField] private float cardRevealDelay = 0.3f;

        private int currentBannerId = 1;

        private void Start()
        {
            resultPanel.SetActive(false);
            pullOneButton.onClick.AddListener(() => DoPull("SINGLE"));
            pullTenButton.onClick.AddListener(() => DoPull("TEN"));
            backButton.onClick.AddListener(() => GameManager.Instance.GoToMain());
            confirmButton.onClick.AddListener(() => resultPanel.SetActive(false));

            UpdateGemDisplay();
        }

        private void DoPull(string pullType)
        {
            SetButtonsInteractable(false);

            ApiClient.Instance.PullGacha(currentBannerId, pullType, result =>
            {
                if (result != null)
                {
                    StartCoroutine(ShowResults(result));
                }
                else
                {
                    Debug.LogWarning("[Gacha] 소환 실패");
                    SetButtonsInteractable(true);
                }
            });
        }

        private IEnumerator ShowResults(GachaPullResult result)
        {
            // 기존 카드 제거
            foreach (Transform child in cardContainer)
                Destroy(child.gameObject);

            // 최고 등급 확인 → 연출 결정
            bool hasSSR = false, hasSR = false;
            foreach (var item in result.results)
            {
                if (item.rarity == "SSR") hasSSR = true;
                if (item.rarity == "SR") hasSR = true;
            }

            // 배경 이펙트
            if (pullEffectSSR != null) pullEffectSSR.SetActive(hasSSR);
            if (pullEffectSR != null) pullEffectSR.SetActive(!hasSSR && hasSR);

            resultPanel.SetActive(true);

            // 카드 순차 공개
            foreach (var item in result.results)
            {
                if (cardPrefab != null)
                {
                    var card = Instantiate(cardPrefab, cardContainer);
                    SetupCard(card, item);
                }
                yield return new WaitForSeconds(cardRevealDelay);
            }

            // 천장 및 보석 업데이트
            pityText.text = $"천장: {result.pity_count}/80";
            gemText.text = result.remaining_gems.ToString();

            SetButtonsInteractable(true);
        }

        private void SetupCard(GameObject card, GachaResultItem item)
        {
            // 카드 배경색 (등급별)
            var bg = card.GetComponent<Image>();
            if (bg != null)
            {
                bg.color = item.rarity switch
                {
                    "SSR" => new Color(1f, 0.84f, 0f),      // 금색
                    "SR"  => new Color(0.7f, 0.5f, 1f),     // 보라
                    _     => new Color(0.6f, 0.6f, 0.6f)    // 회색
                };
            }

            // 이름 텍스트
            var nameText = card.GetComponentInChildren<TextMeshProUGUI>();
            if (nameText != null)
            {
                nameText.text = $"{item.rarity}\n{item.name}";
                if (item.is_new) nameText.text += "\n<color=yellow>NEW!</color>";
            }
        }

        private void UpdateGemDisplay()
        {
            var home = GameManager.Instance.CurrentHomeData;
            if (home != null) gemText.text = home.currency.gem.ToString();
        }

        private void SetButtonsInteractable(bool interactable)
        {
            pullOneButton.interactable = interactable;
            pullTenButton.interactable = interactable;
        }
    }
}
