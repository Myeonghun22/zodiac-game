using System;
using System.Collections.Generic;

namespace ZodiacGame.Network
{
    // ── 공통 응답 래퍼 ──
    [Serializable]
    public class ApiResponse<T>
    {
        public int code;
        public string message;
        public T data;
    }

    // ── 로그인 ──
    [Serializable]
    public class LoginData
    {
        public long user_id;
        public string access_token;
        public string refresh_token;
        public bool is_new_user;
    }

    // ── 홈 ──
    [Serializable]
    public class HomeData
    {
        public ProfileInfo profile;
        public CurrencyInfo currency;
        public IdleRewardPreview idle_reward;
        public int unread_mail_count;
    }

    [Serializable]
    public class ProfileInfo
    {
        public long user_id;
        public string nickname;
        public int level;
        public long exp;
        public long main_team_power;
        public long current_stage_id;
    }

    [Serializable]
    public class CurrencyInfo
    {
        public long gold;
        public long gem;
        public long growth_stone;
        public long promotion_stone;
        public long normal_ticket;
        public long premium_ticket;
    }

    [Serializable]
    public class IdleRewardPreview
    {
        public int accumulated_minutes;
        public int max_idle_minutes;
        public List<RewardItem> rewards;
    }

    [Serializable]
    public class RewardItem
    {
        public string type;
        public long amount;
    }

    // ── 캐릭터 ──
    [Serializable]
    public class CharacterListData
    {
        // JsonUtility는 배열 직접 파싱 불가 → 래퍼 사용
        // 실제로는 JsonHelper로 파싱
    }

    [Serializable]
    public class CharacterInfo
    {
        public long user_character_id;
        public long character_id;
        public string code;
        public string name;
        public string zodiac_type;
        public string rarity;
        public string role_type;
        public string element_type;
        public string position_type;
        public int level;
        public long exp;
        public int promotion;
        public int transcendence;
        public int awakening;
    }

    // ── 가챠 ──
    [Serializable]
    public class GachaPullResult
    {
        public List<GachaResultItem> results;
        public int pity_count;
        public long gems_spent;
        public long remaining_gems;
    }

    [Serializable]
    public class GachaResultItem
    {
        public string reward_type;
        public long reward_target_id;
        public string rarity;
        public string name;
        public bool is_new;
        public int pity_count;
    }

    // ── 전투 ──
    [Serializable]
    public class BattleResult
    {
        public long stage_id;
        public string stage_name;
        public bool victory;
        public int total_turns;
        public long team_power;
        public long recommended_power;
        public float synergy_bonus;
        public List<BattleTurnLog> turn_logs;
        public List<RewardItem> rewards;
    }

    [Serializable]
    public class BattleTurnLog
    {
        public int turn;
        public string actor_name;
        public string action;
        public long damage;
        public bool is_critical;
    }

    // ── JSON 배열 파싱 헬퍼 ──
    public static class JsonHelper
    {
        public static List<T> FromJsonArray<T>(string json)
        {
            string wrapped = "{\"items\":" + json + "}";
            var wrapper = UnityEngine.JsonUtility.FromJson<JsonArrayWrapper<T>>(wrapped);
            return wrapper.items;
        }

        [Serializable]
        private class JsonArrayWrapper<T>
        {
            public List<T> items;
        }
    }
}
