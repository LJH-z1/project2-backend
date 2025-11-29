package ljw.back.service;

import ljw.back.entity.Comment;
import ljw.back.entity.User;
import ljw.back.repository.CommentRepository;
import ljw.back.repository.NewsRepository;
import ljw.back.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserBadgeService {
    private static final long[] SUBMISSION_TIERS = {1, 5, 12};
    private static final long[] COMMENT_TIERS = {5, 15, 40};
    private static final long[] REAL_VOTE_TIERS = {3, 10, 25};
    private static final long[] FAKE_VOTE_TIERS = {3, 10, 25};

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private CommentRepository commentRepository;

    public Map<String, Object> getBadgeSummary(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        long newsSubmitted = newsRepository.countBySubmitterIdAndIsDeletedFalse(userId);
        long commentsPosted = commentRepository.countByUser(user.getUsername());
        long realVotes = commentRepository.countByUserAndVote(user.getUsername(), Comment.VoteType.real);
        long fakeVotes = commentRepository.countByUserAndVote(user.getUsername(), Comment.VoteType.fake);
        long impactScore = newsSubmitted * 5 + commentsPosted * 2 + realVotes + fakeVotes;

        Map<String, Object> contributions = new HashMap<>();
        contributions.put("newsSubmitted", newsSubmitted);
        contributions.put("commentsPosted", commentsPosted);
        contributions.put("realVotes", realVotes);
        contributions.put("fakeVotes", fakeVotes);
        contributions.put("impactScore", impactScore);

        List<Map<String, Object>> badges = new ArrayList<>();
        badges.add(buildBadge(
                "trailblazer",
                "Trailblazer",
                "Submitting verified news keeps the community informed.",
                "News submitted",
                newsSubmitted,
                SUBMISSION_TIERS,
                "#fcd34d"
        ));
        badges.add(buildBadge(
                "conversationist",
                "Conversation Catalyst",
                "Your comments keep investigations active.",
                "Comments posted",
                commentsPosted,
                COMMENT_TIERS,
                "#38bdf8"
        ));
        badges.add(buildBadge(
                "truthseeker",
                "Truth Seeker",
                "Accurately marks trustworthy stories.",
                "Real votes",
                realVotes,
                REAL_VOTE_TIERS,
                "#34d399"
        ));
        badges.add(buildBadge(
                "mythbreaker",
                "Myth Breaker",
                "Spots misinformation before it spreads.",
                "Fake votes",
                fakeVotes,
                FAKE_VOTE_TIERS,
                "#f87171"
        ));

        Map<String, Object> featuredBadge = badges.stream()
                .filter(b -> Boolean.TRUE.equals(b.get("unlocked")))
                .max((a, b) -> Integer.compare(tierRank((String) a.get("tier")), tierRank((String) b.get("tier"))))
                .orElse(badges.get(0));

        Map<String, Object> response = new HashMap<>();
        response.put("contributions", contributions);
        response.put("badges", badges);
        response.put("featuredBadge", featuredBadge);
        return response;
    }

    private Map<String, Object> buildBadge(
            String code,
            String title,
            String description,
            String metricLabel,
            long value,
            long[] tiers,
            String accent
    ) {
        String tier = resolveTier(value, tiers);
        long nextThreshold = nextThreshold(value, tiers);
        double progress = computeProgress(value, tiers, nextThreshold);

        Map<String, Object> badge = new HashMap<>();
        badge.put("code", code);
        badge.put("title", title);
        badge.put("description", description);
        badge.put("tier", tier);
        badge.put("metricLabel", metricLabel);
        badge.put("currentValue", value);
        badge.put("nextThreshold", nextThreshold);
        badge.put("progress", progress);
        badge.put("accent", accent);
        badge.put("unlocked", !"None".equals(tier));
        return badge;
    }

    private String resolveTier(long value, long[] tiers) {
        if (tiers.length == 0) {
            return value > 0 ? "Bronze" : "None";
        }
        if (value >= tiers[tiers.length - 1]) {
            return "Gold";
        }
        if (tiers.length >= 2 && value >= tiers[1]) {
            return "Silver";
        }
        if (value >= tiers[0]) {
            return "Bronze";
        }
        return "None";
    }

    private long nextThreshold(long value, long[] tiers) {
        for (long tier : tiers) {
            if (value < tier) {
                return tier;
            }
        }
        return -1;
    }

    private long previousThreshold(long value, long[] tiers) {
        long previous = 0;
        for (long tier : tiers) {
            if (value < tier) {
                return previous;
            }
            previous = tier;
        }
        return tiers.length == 0 ? 0 : tiers[tiers.length - 1];
    }

    private double computeProgress(long value, long[] tiers, long nextThreshold) {
        if (nextThreshold == -1) {
            return 1.0;
        }
        long previous = previousThreshold(value, tiers);
        long span = Math.max(1, nextThreshold - previous);
        double progress = (double) (value - previous) / span;
        return Math.min(1.0, Math.max(0.0, progress));
    }

    private int tierRank(String tier) {
        return switch (tier) {
            case "Gold" -> 3;
            case "Silver" -> 2;
            case "Bronze" -> 1;
            default -> 0;
        };
    }
}

