package interview.hkex_lmec_2026.coding;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 题库：排球比赛计分系统，选出分数最高的球队（OOP）
 *
 * 猎头原话只有"排球比赛计分，选出分数最高的球队"，下面按两种输入各 mock 一道完整题目
 *
 * 两题共用的规则
 * - 一场比赛五局三胜，先赢 3 局的一方胜（合法比分只有 3:0、3:1、3:2 及其反向）
 * - 联赛积分：3:0、3:1 胜方 3 分，负方 0 分；3:2 胜方 2 分，负方 1 分
 * - 排名：积分高者靠前；积分相同比胜场；再比局分差（赢局 - 输局）；再按队名字典序
 * - 队名不含空格；非法输入抛 IllegalArgumentException
 *
 * 题目 1（Solution1）：输入整场比分
 * - 输入：List<String> results，每条形如 "Lions 3-1 Tigers"（主队 主队局数-客队局数 客队）
 * - 输出：List<String>，按排名排好的队名，第一个就是积分最高的队
 * - 示例
 *     - 输入：["Lions 3-2 Tigers", "Bears 3-0 Tigers", "Lions 3-1 Bears"]
 *     - Lions 2 + 3 = 5 分；Bears 3 + 0 = 3 分；Tigers 1 + 0 = 1 分
 *     - 输出：["Lions", "Bears", "Tigers"]
 * - 非法输入：格式不对、比分不合法（如 2-1、3-3）、主客队相同
 *
 * 题目 2（Solution2）：输入逐球得分
 * - 输入：List<String> matches，每条形如 "Lions Tigers HHAH..."（主队 客队 每一球谁得分，H 主队 / A 客队）
 * - 局的规则：前 4 局先到 25 分且领先 2 分赢一局；第 5 局先到 15 分且领先 2 分
 * - 要求实现 VolleyballMatch 类：scorePoint(boolean homeScored)、isFinished()、homeSets()、awaySets()
 * - 输出：同题目 1
 * - 示例
 *     - 输入：["Lions Tigers HHH...H"]（75 个 H，每局 25:0）
 *     - 输出：["Lions", "Tigers"]
 * - 非法输入：比赛结束后还有得分、得分序列打完比赛还没结束、出现 H/A 以外的字符
 *
 * 设计思路
 * - 积分和排名两题一样，抽成 League（record 收主客队和局数，ranking 输出排名）
 * - League 只要每场的局数，不关心局数是怎么来的
 *     - 题目 1：解析字符串得到局数，直接 record
 *     - 题目 2：用 VolleyballMatch 逐球算出局数，再 record
 * - 局数校验放在 League.record 里（题目 1 的局数来自外部输入，必须校验）
 *
 * 易错点
 * - 赢一局要同时满足到达目标分和领先 2 分（24:24 后要打到 26:24 等）
 * - 决胜局是第 5 局（已打完 4 局，即 2:2），目标分是 15
 * - 比赛结束后不能再得分；得分序列结束时比赛必须已结束
 * - 排序比较器要写全，积分相同时结果要确定
 *
 * 追问
 * - 两种输入同时存在（有的比赛逐球录入，有的直接录比分）：抽一个 MatchResult(home, away, homeSets, awaySets)，League 只收它
 * - 积分规则会换：抽 ScoringRule 接口（输入胜负局数，返回双方积分），League 构造时传入
 * - 实时查询排名、比赛很多：每次 record 后维护 TreeSet（先删旧的 TeamStanding，改完再插回去）
 */
public class VolleyballLeague {

    static final int SETS_TO_WIN = 3;

    static class TeamStanding {
        final String team;
        int points, wins, setsWon, setsLost;

        TeamStanding(String team) {
            this.team = team;
        }

        int setDiff() {
            return setsWon - setsLost;
        }
    }

    // 两题共用：录入每场局数，输出排名
    static class League {
        private final Map<String, TeamStanding> standings = new HashMap<>();

        void record(String home, String away, int homeSets, int awaySets) {
            if (home == null || away == null || home.equals(away)) {
                throw new IllegalArgumentException("invalid teams");
            }
            int winSets = Math.max(homeSets, awaySets), loseSets = Math.min(homeSets, awaySets);
            if (winSets != SETS_TO_WIN || loseSets < 0 || loseSets >= SETS_TO_WIN) {
                throw new IllegalArgumentException("invalid sets " + homeSets + "-" + awaySets);
            }

            TeamStanding h = standings.computeIfAbsent(home, TeamStanding::new);
            TeamStanding a = standings.computeIfAbsent(away, TeamStanding::new);
            boolean homeWin = homeSets > awaySets;
            TeamStanding winner = homeWin ? h : a, loser = homeWin ? a : h;

            // 3:2 胜方 2 分负方 1 分；3:0、3:1 胜方 3 分
            if (loseSets == 2) {
                winner.points += 2;
                loser.points += 1;
            } else {
                winner.points += 3;
            }
            winner.wins++;
            winner.setsWon += winSets;
            winner.setsLost += loseSets;
            loser.setsWon += loseSets;
            loser.setsLost += winSets;
        }

        List<String> ranking() {
            List<TeamStanding> list = new ArrayList<>(standings.values());
            list.sort(Comparator.comparingInt((TeamStanding t) -> t.points).reversed()
                    .thenComparing(Comparator.comparingInt((TeamStanding t) -> t.wins).reversed())
                    .thenComparing(Comparator.comparingInt(TeamStanding::setDiff).reversed())
                    .thenComparing(t -> t.team));
            List<String> names = new ArrayList<>();
            for (TeamStanding t : list) names.add(t.team);
            return names;
        }
    }

    // 题目 1：输入整场比分
    public static class Solution1 {

        public List<String> rank(List<String> results) {
            League league = new League();
            for (String line : results) {
                String[] p = line.trim().split("\\s+");
                if (p.length != 3) throw new IllegalArgumentException("bad line: " + line);
                String[] sets = p[1].split("-");
                if (sets.length != 2) throw new IllegalArgumentException("bad score: " + p[1]);
                // NumberFormatException 是 IllegalArgumentException 的子类
                league.record(p[0], p[2], Integer.parseInt(sets[0]), Integer.parseInt(sets[1]));
            }
            return league.ranking();
        }
    }

    // 题目 2：输入逐球得分
    public static class Solution2 {

        public static class VolleyballMatch {
            static final int POINTS_PER_SET = 25;
            static final int POINTS_DECIDING_SET = 15;
            static final int MIN_LEAD = 2;

            private int homePoints, awayPoints;
            private int homeSets, awaySets;

            public void scorePoint(boolean homeScored) {
                if (isFinished()) throw new IllegalStateException("match finished");
                if (homeScored) homePoints++;
                else awayPoints++;

                // 已打完 4 局（2:2）时当前是决胜局
                int target = homeSets + awaySets == 4 ? POINTS_DECIDING_SET : POINTS_PER_SET;
                if (homePoints >= target && homePoints - awayPoints >= MIN_LEAD) {
                    homeSets++;
                    homePoints = awayPoints = 0;
                } else if (awayPoints >= target && awayPoints - homePoints >= MIN_LEAD) {
                    awaySets++;
                    homePoints = awayPoints = 0;
                }
            }

            public boolean isFinished() {
                return homeSets == SETS_TO_WIN || awaySets == SETS_TO_WIN;
            }

            public int homeSets() {
                return homeSets;
            }

            public int awaySets() {
                return awaySets;
            }
        }

        public List<String> rank(List<String> matches) {
            League league = new League();
            for (String line : matches) {
                String[] p = line.trim().split("\\s+");
                if (p.length != 3) throw new IllegalArgumentException("bad line: " + line);
                VolleyballMatch m = new VolleyballMatch();
                for (char c : p[2].toCharArray()) {
                    if (c != 'H' && c != 'A') throw new IllegalArgumentException("bad rally: " + c);
                    if (m.isFinished()) throw new IllegalArgumentException("rally after match end");
                    m.scorePoint(c == 'H');
                }
                if (!m.isFinished()) throw new IllegalArgumentException("match not finished");
                league.record(p[0], p[1], m.homeSets(), m.awaySets());
            }
            return league.ranking();
        }
    }

    public static class TestSolution1 {

        private final Solution1 s = new Solution1();

        @Test
        public void example() {
            Assert.assertEquals(Arrays.asList("Lions", "Bears", "Tigers"),
                    s.rank(Arrays.asList("Lions 3-2 Tigers", "Bears 3-0 Tigers", "Lions 3-1 Bears")));
        }

        @Test
        public void tieBreak() {
            // A、B 都是 2 分 1 胜、局分差 +1，按队名；X、Y 都是 1 分 0 胜、局分差 -1，按队名
            Assert.assertEquals(Arrays.asList("C", "A", "B", "X", "Y", "Z"),
                    s.rank(Arrays.asList("A 3-2 X", "Y 2-3 B", "C 3-0 Z")));
            // Q 3 分 1 胜；P 输三场 2:3 也是 3 分但 0 胜
            List<String> r = s.rank(Arrays.asList("Q 3-1 R", "P 2-3 S", "P 2-3 T", "P 2-3 U"));
            Assert.assertTrue(r.indexOf("Q") < r.indexOf("P"));
        }

        @Test
        public void empty() {
            Assert.assertEquals(Collections.emptyList(), s.rank(Collections.<String>emptyList()));
        }

        @Test
        public void invalid() {
            String[] bad = {"A 2-1 B", "A 3-3 B", "A 4-1 B", "A 3-1 A", "A 3:1 B", "A 3-x B", "A 3-1"};
            for (String line : bad) {
                try {
                    s.rank(Collections.singletonList(line));
                    Assert.fail("should reject: " + line);
                } catch (IllegalArgumentException expected) {
                }
            }
        }
    }

    public static class TestSolution2 {

        private final Solution2 s = new Solution2();

        private static String repeat(String x, int n) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < n; i++) sb.append(x);
            return sb.toString();
        }

        @Test
        public void example() {
            Assert.assertEquals(Arrays.asList("Lions", "Tigers"),
                    s.rank(Collections.singletonList("Lions Tigers " + repeat("H", 75))));
        }

        @Test
        public void needTwoPointLead() {
            Solution2.VolleyballMatch m = new Solution2.VolleyballMatch();
            for (char c : (repeat("HA", 24) + "HA").toCharArray()) m.scorePoint(c == 'H');
            // 25:25，还没赢
            Assert.assertEquals(0, m.homeSets());
            m.scorePoint(true);  // 26:25
            Assert.assertEquals(0, m.homeSets());
            m.scorePoint(true);  // 27:25
            Assert.assertEquals(1, m.homeSets());
        }

        @Test
        public void decidingSetTo15() {
            String rallies = repeat("H", 25) + repeat("A", 25) + repeat("H", 25) + repeat("A", 25) + repeat("A", 15);
            // B 3:2 胜：B 2 分，A 1 分
            Assert.assertEquals(Arrays.asList("B", "A"), s.rank(Collections.singletonList("A B " + rallies)));
        }

        @Test
        public void invalid() {
            String[] bad = {
                    "A B " + repeat("H", 76),   // 比赛结束后还有得分
                    "A B " + repeat("H", 74),   // 比赛没打完
                    "A B HHX",                  // 非法字符
                    "A A " + repeat("H", 75),   // 主客队相同
                    "A " + repeat("H", 75),     // 格式不对
            };
            for (String line : bad) {
                try {
                    s.rank(Collections.singletonList(line));
                    Assert.fail("should reject: " + line);
                } catch (IllegalArgumentException expected) {
                }
            }
        }
    }
}
