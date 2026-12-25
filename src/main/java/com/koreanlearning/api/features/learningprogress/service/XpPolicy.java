package com.koreanlearning.api.features.learningprogress.service;

/** Central XP rules. Callers provide the already validated activity accuracy. */
public final class XpPolicy {
    private XpPolicy() {}

    // Tinh XP cho mot luot hoc. Ham nay chi tinh diem, khong ghi vao database.
    // XP hom nay: cong thuc cho tung luot hoc truoc khi tong hop trong Nhat ky.
    public static int calculate(int baseXp, Integer accuracyPercent, int streakDays, double repeatMultiplier) {
        // Diem co ban va so ngay khong duoc am. He so lap lai tu 0 den 1 chi co the giam hoac giu diem.
        if (baseXp < 0) throw new IllegalArgumentException("baseXp must not be negative");
        if (accuracyPercent != null && (accuracyPercent < 0 || accuracyPercent > 100)) {
            throw new IllegalArgumentException("accuracyPercent must be between 0 and 100");
        }
        if (streakDays < 0) throw new IllegalArgumentException("streakDays must not be negative");
        if (!Double.isFinite(repeatMultiplier) || repeatMultiplier < 0.0 || repeatMultiplier > 1.0) {
            throw new IllegalArgumentException("repeatMultiplier must be between 0 and 1");
        }

        // Dung 100% thuong 10 XP, tu 90% den duoi 100% thuong 5 XP. Khong co diem chinh xac thi khong thuong.
        int accuracyBonus = accuracyPercent == null ? 0
                : accuracyPercent == 100 ? 10
                : accuracyPercent >= 90 ? 5 : 0;
        // Chuoi hoc du 7, 14 va 30 ngay lan luot nhan he so 1.1, 1.2 va 1.5.
        double streakMultiplier = streakDays >= 30 ? 1.5
                : streakDays >= 14 ? 1.2
                : streakDays >= 7 ? 1.1 : 1.0;
        // Cong thuong truoc khi nhan hai he so, sau do lam tron. Vi du (15 + 10) x 1 x 1.1 = 27.5 thanh 28 XP.
        return (int) Math.round((baseXp + accuracyBonus) * repeatMultiplier * streakMultiplier);
    }

    // Hanh trinh > Lv: Doi tong XP tich luy thanh cap do. Moi khoang XP co moc bat dau va buoc tang rieng.
    public static int level(long xp) {
        if (xp <= 500) return 1 + (int) Math.min(4, xp / 125);
        if (xp <= 2500) return 6 + (int) ((xp - 501) / 200);
        if (xp <= 7500) return 16 + (int) ((xp - 2501) / 500);
        if (xp <= 18000) return 31 + (int) ((xp - 7501) / 700);
        if (xp <= 35000) return 51 + (int) ((xp - 18001) / 1133);
        return (int) Math.min(100, 76 + (xp - 35001) / 1500);
    }

    // Chon danh hieu tieng Han theo cap do hien tai tren man Hanh trinh.
    public static String title(int level) {
        if (level <= 5) return "한글 입문";
        if (level <= 15) return "초급1 TOPIK1";
        if (level <= 30) return "초급2 TOPIK2";
        if (level <= 50) return "중급1 TOPIK3";
        if (level <= 75) return "중급2 TOPIK4";
        return "고급 TOPIK5–6";
    }

    // Chuoi ngay hoc: LearningAttemptRepository.activity dung he so nay truoc khi ghi XP vao learning_events.
    public static double streakMultiplier(int streakDays) {
        if (streakDays >= 30) return 1.5;
        if (streakDays >= 14) return 1.2;
        if (streakDays >= 7) return 1.1;
        return 1.0;
    }
}
