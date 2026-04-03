-- ============================================================
-- 12지신 방치형 RPG - 초기 시드 데이터 (MVP)
-- 자령(쥐), 축담(소), 인화(호랑이), 묘린(토끼)
-- ============================================================

-- ────────────────────────────────────────────────
-- 1. 캐릭터 마스터 (초기 4종)
-- ────────────────────────────────────────────────

INSERT INTO mst_character (character_id, code, name, zodiac_type, rarity, role_type, element_type, position_type,
                           base_hp, base_attack, base_defense, base_speed, crit_rate, crit_damage, description)
VALUES
-- 자령 - 서브 딜러, 수 속성, 후열
(101, 'JARYEONG', '자령', 'RAT', 'SR', 'SUB_DEALER', 'WATER', 'BACK',
 2800, 420, 180, 120, 15.00, 150.00,
 '암영의 척후. 후열 저격과 다단히트에 특화된 기동형 딜러. 치명타 보조와 골드 보상 증가 패시브를 보유.'),

-- 축담 - 메인 탱커, 토 속성, 전열
(102, 'CHUKDAM', '축담', 'OX', 'SR', 'TANK', 'EARTH', 'FRONT',
 5200, 220, 450, 85, 5.00, 120.00,
 '대지의 수호자. 도발과 보호막으로 아군을 지키는 철벽 탱커. 체력이 낮을수록 방어력이 상승.'),

-- 인화 - 메인 딜러, 화 속성, 전열/중열
(103, 'INHWA', '인화', 'TIGER', 'SSR', 'MAIN_DEALER', 'FIRE', 'FRONT',
 3200, 580, 200, 105, 20.00, 180.00,
 '맹염의 전사. 고화력 광역 딜러로 보스 추가 피해를 보유. 체력이 높을 때 공격력이 증가.'),

-- 묘린 - 힐러/서포터, 목 속성, 후열
(104, 'MYORIN', '묘린', 'RABBIT', 'SR', 'HEALER', 'WOOD', 'BACK',
 3000, 280, 220, 95, 8.00, 120.00,
 '월광의 치유사. 단일/전체 회복과 상태이상 해제를 겸비한 서포터. 파티의 감정적 완충 역할.');


-- ────────────────────────────────────────────────
-- 2. 캐릭터 스킬 마스터
-- ────────────────────────────────────────────────

-- === 자령 스킬 (5종) ===
INSERT INTO mst_character_skill (skill_id, character_id, skill_type, name, description, unlock_level,
                                  base_multiplier, cooldown_sec, target_type, effect_type, sort_order)
VALUES
(1001, 101, 'BASIC',    '그림자 송곳니',   '적 1인에게 빠르게 2회 공격',                    1,  110.00, 0,    'SINGLE_ENEMY',  'DAMAGE',      1),
(1002, 101, 'ACTIVE',   '암영 질주',       '후열 적 1인 돌진 공격 및 약화 부여',            10, 250.00, 8.00, 'BACK_ENEMY',    'DAMAGE_DEBUFF', 2),
(1003, 101, 'ACTIVE',   '재빠른 손놀림',   '공격속도 및 치명타 확률 증가',                  20, 0,      12.00,'SELF',          'BUFF',        3),
(1004, 101, 'ULTIMATE', '밤쥐의 잔상',     '적 후열 전체에 다단히트 공격',                  40, 380.00, 25.00,'BACK_ALL_ENEMY','DAMAGE',      4),
(1005, 101, 'PASSIVE',  '빈틈 포착',       '치명타 피해 +15%, 스테이지 골드 보상 +10%',     1,  15.00,  0,    'SELF',          'PASSIVE_BUFF',5),

-- === 축담 스킬 (5종) ===
(2001, 102, 'BASIC',    '암석 격타',       '전방 적 1인에게 기본 공격',                     1,  100.00, 0,    'SINGLE_ENEMY',  'DAMAGE',      1),
(2002, 102, 'ACTIVE',   '철벽 돌진',       '전방 적 도발 및 방어력 증가',                   10, 150.00, 10.00,'FRONT_ENEMY',   'DAMAGE_TAUNT',2),
(2003, 102, 'ACTIVE',   '대지의 방패',     '자신 또는 아군 전체에 보호막 부여',             20, 0,      14.00,'ALL_ALLY',      'SHIELD',      3),
(2004, 102, 'ULTIMATE', '불굴의 산맥',     '광역 타격 + 아군 전체 피해 감소',               40, 280.00, 25.00,'ALL_ENEMY',     'DAMAGE_BUFF', 4),
(2005, 102, 'PASSIVE',  '수호자의 의지',   '체력 30% 이하 시 방어력 40% 증가',              1,  40.00,  0,    'SELF',          'PASSIVE_BUFF',5),

-- === 인화 스킬 (5종) ===
(3001, 103, 'BASIC',    '열염참',          '전방 적 1인에게 화염 베기',                     1,  120.00, 0,    'SINGLE_ENEMY',  'DAMAGE',      1),
(3002, 103, 'ACTIVE',   '맹수의 포효',     '전방 광역 피해 및 방어 감소',                   10, 300.00, 9.00, 'FRONT_ALL_ENEMY','DAMAGE_DEBUFF',2),
(3003, 103, 'ACTIVE',   '작열 발톱',       '체력 비율 가장 높은 적 강타',                   20, 420.00, 10.00,'HIGHEST_HP_ENEMY','DAMAGE',    3),
(3004, 103, 'ULTIMATE', '호염왕참',        '전방 광역 대폭발 피해',                         40, 520.00, 25.00,'ALL_ENEMY',     'DAMAGE',      4),
(3005, 103, 'PASSIVE',  '왕의 본능',       '체력 70% 이상 시 공격력 20% 증가',              1,  20.00,  0,    'SELF',          'PASSIVE_BUFF',5),

-- === 묘린 스킬 (5종) ===
(4001, 104, 'BASIC',    '월광의 파편',     '적 1인에게 빛 속성 공격',                       1,  90.00,  0,    'SINGLE_ENEMY',  'DAMAGE',      1),
(4002, 104, 'ACTIVE',   '은월 치유',       '체력 가장 낮은 아군 1인 대량 회복',             10, 320.00, 8.00, 'LOWEST_HP_ALLY','HEAL',        2),
(4003, 104, 'ACTIVE',   '달의 장막',       '아군 전체 보호 및 디버프 해제',                 20, 180.00, 14.00,'ALL_ALLY',      'HEAL_CLEANSE',3),
(4004, 104, 'ULTIMATE', '만월의 축복',     '아군 전체 대량 회복 + 공격력 증가 버프',         40, 450.00, 25.00,'ALL_ALLY',      'HEAL_BUFF',   4),
(4005, 104, 'PASSIVE',  '고요한 심장',     '아군 회복량 +12% 보정',                         1,  12.00,  0,    'ALL_ALLY',      'PASSIVE_BUFF',5);


-- ────────────────────────────────────────────────
-- 3. 초기 스테이지 (1챕터, 20스테이지)
-- ────────────────────────────────────────────────

INSERT INTO mst_stage (stage_id, chapter_no, stage_no, name, recommended_power,
                       idle_gold_per_min, idle_exp_per_min)
VALUES
(1,  1, 1,  '어둠의 숲 입구',      500,   10,  5),
(2,  1, 2,  '안개 낀 오솔길',      600,   12,  6),
(3,  1, 3,  '속삭이는 덤불',       720,   14,  7),
(4,  1, 4,  '부서진 다리',         860,   17,  8),
(5,  1, 5,  '늑대의 영역',        1000,   20, 10),
(6,  1, 6,  '썩은 나무 광장',     1200,   24, 12),
(7,  1, 7,  '버려진 제단',        1400,   28, 14),
(8,  1, 8,  '독안개 협곡',        1650,   33, 16),
(9,  1, 9,  '유령 감시탑',        1900,   38, 19),
(10, 1, 10, '흑월의 전령 (보스)',  2200,   44, 22),
(11, 1, 11, '봉인된 계곡 입구',   2500,   50, 25),
(12, 1, 12, '고대 석상의 길',     2850,   57, 28),
(13, 1, 13, '이끼 낀 폐허',       3200,   64, 32),
(14, 1, 14, '지하 수맥',          3600,   72, 36),
(15, 1, 15, '수정 동굴',          4000,   80, 40),
(16, 1, 16, '마력의 샘',          4500,   90, 45),
(17, 1, 17, '영혼의 회랑',        5000,  100, 50),
(18, 1, 18, '흑월 사원 외곽',     5600,  112, 56),
(19, 1, 19, '사원 내부 - 제1전',  6200,  124, 62),
(20, 1, 20, '흑월의 수호자 (보스)', 7000, 140, 70);


-- ────────────────────────────────────────────────
-- 4. 기본 아이템 마스터
-- ────────────────────────────────────────────────

INSERT INTO mst_item (item_id, code, name, item_type, rarity, description, max_stack, sell_price)
VALUES
(501, 'GROWTH_STONE_S',    '하급 성장석',     'GROWTH_MATERIAL',  'COMMON',   '캐릭터 레벨업에 사용',          9999, 10),
(502, 'GROWTH_STONE_M',    '중급 성장석',     'GROWTH_MATERIAL',  'UNCOMMON', '캐릭터 레벨업에 사용',          9999, 50),
(503, 'GROWTH_STONE_L',    '상급 성장석',     'GROWTH_MATERIAL',  'RARE',     '캐릭터 레벨업에 사용',          9999, 200),
(504, 'PROMOTION_STONE_S', '하급 승급석',     'PROMOTION_MATERIAL','COMMON',  '캐릭터 승급에 사용',            9999, 20),
(505, 'PROMOTION_STONE_M', '중급 승급석',     'PROMOTION_MATERIAL','UNCOMMON','캐릭터 승급에 사용',            9999, 100),
(506, 'EQUIP_ENHANCE_S',   '하급 강화석',     'ENHANCE_MATERIAL', 'COMMON',   '장비 강화에 사용',              9999, 15),
(507, 'EQUIP_ENHANCE_M',   '중급 강화석',     'ENHANCE_MATERIAL', 'UNCOMMON', '장비 강화에 사용',              9999, 75),
(508, 'NORMAL_SUMMON_FRAG', '일반 소환 조각', 'SUMMON_FRAGMENT',  'COMMON',   '10개 모으면 일반 소환권 1장',    9999, 5),
(509, 'PREMIUM_SUMMON_FRAG','고급 소환 조각', 'SUMMON_FRAGMENT',  'RARE',     '10개 모으면 고급 소환권 1장',    9999, 50);


-- ────────────────────────────────────────────────
-- 5. 기본 장비 마스터 (시작 장비)
-- ────────────────────────────────────────────────

INSERT INTO mst_equipment (equipment_id, code, name, slot_type, rarity, tier, base_hp, base_attack, base_defense)
VALUES
(601, 'WEAPON_STARTER_RAT',     '낡은 단검',       'WEAPON',    'COMMON', 1,    0, 30, 0),
(602, 'WEAPON_STARTER_OX',      '무딘 대방패',     'WEAPON',    'COMMON', 1,    0, 15, 20),
(603, 'WEAPON_STARTER_TIGER',   '녹슨 대검',       'WEAPON',    'COMMON', 1,    0, 40, 0),
(604, 'WEAPON_STARTER_RABBIT',  '나뭇가지 지팡이', 'WEAPON',    'COMMON', 1,    0, 20, 0),
(605, 'HELMET_STARTER',         '가죽 투구',       'HELMET',    'COMMON', 1,   50,  0, 10),
(606, 'ARMOR_STARTER',          '천 갑옷',         'ARMOR',     'COMMON', 1,  100,  0, 15),
(607, 'ACCESSORY_RING_STARTER', '나무 반지',       'ACCESSORY', 'COMMON', 1,   20,  5,  5),
(608, 'ACCESSORY_NECK_STARTER', '돌 목걸이',       'ACCESSORY', 'COMMON', 1,   30,  0, 10);


-- ────────────────────────────────────────────────
-- 6. 기본 가챠 배너 (상시 배너)
-- ────────────────────────────────────────────────

INSERT INTO mst_gacha_banner (banner_id, name, banner_type, start_at, end_at, pity_count, is_active)
VALUES
(1, '상시 소환', 'NORMAL', '2025-01-01 00:00:00', '2099-12-31 23:59:59', 80, TRUE);

-- 상시 배너 소환 풀 (가중치 기반)
-- SSR 3%, SR 22%, R 75%  →  weight 기준: SSR=30, SR=220(4종 55씩), R=750
INSERT INTO mst_gacha_pool (banner_id, reward_type, reward_target_id, rarity, weight_value, is_pickup)
VALUES
-- SSR: 인화
(1, 'CHARACTER', 103, 'SSR', 30,  FALSE),
-- SR: 자령, 축담, 묘린
(1, 'CHARACTER', 101, 'SR',  73,  FALSE),
(1, 'CHARACTER', 102, 'SR',  73,  FALSE),
(1, 'CHARACTER', 104, 'SR',  74,  FALSE),
-- R: 아이템으로 채움
(1, 'ITEM', 501, 'R', 250, FALSE),
(1, 'ITEM', 504, 'R', 250, FALSE),
(1, 'ITEM', 506, 'R', 250, FALSE);


-- ────────────────────────────────────────────────
-- 7. 스테이지 보상 (1챕터 보스 클리어 보상)
-- ────────────────────────────────────────────────

INSERT INTO mst_stage_reward (reward_group_id, reward_type, reward_target_id, reward_amount, drop_rate, min_amount, max_amount)
VALUES
-- 10스테이지 보스 클리어 보상
(10, 'GOLD',            NULL, 5000,  100.00, 5000,  5000),
(10, 'GROWTH_STONE',    NULL, 100,   100.00, 100,   100),
(10, 'ITEM',            501,  5,     50.00,  3,     8),
(10, 'NORMAL_TICKET',   NULL, 1,     30.00,  1,     1),
-- 20스테이지 보스 클리어 보상
(20, 'GOLD',            NULL, 15000, 100.00, 15000, 15000),
(20, 'GROWTH_STONE',    NULL, 300,   100.00, 300,   300),
(20, 'ITEM',            502,  3,     60.00,  2,     5),
(20, 'PREMIUM_TICKET',  NULL, 1,     20.00,  1,     1);
