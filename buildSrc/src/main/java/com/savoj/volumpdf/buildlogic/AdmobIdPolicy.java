package com.savoj.volumpdf.buildlogic;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * Вибір AdMob ID для збірки (рішення Власника 2026-12-04, OWNER_INBOX п. 16, варіант А).
 *
 * <ul>
 *   <li>Без {@code -Pproduction=true}: КОЖЕН варіант (debug, release, QA-копія, AAB закритого тесту) бере
 *       офіційні тестові ID Google. Файл {@code admob.properties} при цьому не відкривається взагалі.</li>
 *   <li>З {@code -Pproduction=true}: лише release бере бойові ID з {@code admob.properties}. Немає файла,
 *       ключа, хибний формат, різні видавці чи тестові ID у файлі: збірка падає. debug лишається тестовим.</li>
 *   <li>З {@code -Pproduction=true} ID банера й міжсторінкового блока мають бути різними (1.0.5): однаковий
 *       ID означає помилку створення блоків у AdMob. Порівняння без виведення значень.</li>
 *   <li>{@code -Pproduction=true} разом із {@code applicationIdSuffix} чи зміненим {@code applicationId}
 *       (QA-копія): збірка падає завжди.</li>
 * </ul>
 * Повідомлення про помилки й мітки в лозі НІКОЛИ не містять самих ID (червона лінія 3).
 */
public final class AdmobIdPolicy {

    public static final String TEST_PUBLISHER = "ca-app-pub-3940256099942544";
    /** Публічний applicationId Anti PDF у Play; будь-який інший означає QA-копію. */
    public static final String BASE_APPLICATION_ID = "com.savoj.volumpdf.anti";

    public static final String KEY_APP_ID = "admob.appId";
    public static final String KEY_BANNER = "admob.bannerAdUnitId";
    public static final String KEY_INTERSTITIAL = "admob.interstitialAdUnitId";

    public static final AdmobIds TEST = new AdmobIds(
            TEST_PUBLISHER + "~3347511713",
            TEST_PUBLISHER + "/6300978111",
            TEST_PUBLISHER + "/1033173712",
            false);

    private static final Pattern APP_ID = Pattern.compile("^ca-app-pub-\\d{16}~\\d{10}$");
    private static final Pattern UNIT_ID = Pattern.compile("^ca-app-pub-\\d{16}/\\d{10}$");

    private AdmobIdPolicy() {
    }

    /** Значення властивості Gradle {@code production}: лише рядок "true" (без урахування регістру). */
    public static boolean isProductionFlag(Object propertyValue) {
        return propertyValue != null && "true".equalsIgnoreCase(propertyValue.toString().trim());
    }

    /** QA-копія: непорожній суфікс або applicationId, відмінний від публічного. */
    public static boolean isQaCopy(String applicationIdSuffix, String finalApplicationId) {
        boolean suffix = applicationIdSuffix != null && !applicationIdSuffix.trim().isEmpty();
        boolean otherId = finalApplicationId != null && !BASE_APPLICATION_ID.equals(finalApplicationId);
        return suffix || otherId;
    }

    /**
     * Головне правило. {@code release} = тип збірки release; {@code qaCopy} = див. {@link #isQaCopy}.
     * Файл читається лише для release з прапорцем.
     */
    public static AdmobIds select(boolean productionFlag, boolean release, boolean qaCopy, File admobProperties) {
        requireNotQaCopy(productionFlag, qaCopy);
        if (!productionFlag || !release) {
            return TEST;
        }
        return readProduction(admobProperties);
    }

    public static void requireNotQaCopy(boolean productionFlag, boolean qaCopy) {
        if (productionFlag && qaCopy) {
            throw new AdmobPolicyException("-Pproduction=true разом з applicationIdSuffix або зміненим applicationId "
                    + "(QA-копія). Бойова реклама в QA-копії заборонена: прибери суфікс або збирай без -Pproduction=true.");
        }
    }

    static AdmobIds readProduction(File file) {
        if (file == null || !file.isFile()) {
            throw new AdmobPolicyException("-Pproduction=true, але немає admob.properties у корені проєкту. "
                    + "Скопіюй admob.properties.example у admob.properties і впиши свої ID (docs/release/ADMOB_SETUP.md).");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file.toPath())) {
            p.load(in);
        } catch (IOException e) {
            throw new AdmobPolicyException("-Pproduction=true, але admob.properties не вдалося прочитати ("
                    + e.getClass().getSimpleName() + ").");
        }
        String app = value(p, KEY_APP_ID);
        String banner = value(p, KEY_BANNER);
        String inter = value(p, KEY_INTERSTITIAL);
        List<String> missing = new ArrayList<>();
        if (app.isEmpty()) missing.add(KEY_APP_ID);
        if (banner.isEmpty()) missing.add(KEY_BANNER);
        if (inter.isEmpty()) missing.add(KEY_INTERSTITIAL);
        if (!missing.isEmpty()) {
            throw new AdmobPolicyException("-Pproduction=true, але в admob.properties немає або порожні ключі: "
                    + String.join(", ", missing) + ".");
        }
        if (!APP_ID.matcher(app).matches()) {
            throw new AdmobPolicyException(KEY_APP_ID + " має вигляд ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY (з тильдою ~).");
        }
        if (!UNIT_ID.matcher(banner).matches()) {
            throw new AdmobPolicyException(KEY_BANNER + " має вигляд ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY (зі слешем /).");
        }
        if (!UNIT_ID.matcher(inter).matches()) {
            throw new AdmobPolicyException(KEY_INTERSTITIAL + " має вигляд ca-app-pub-XXXXXXXXXXXXXXXX/YYYYYYYYYY (зі слешем /).");
        }
        String pub = app.substring(0, app.indexOf('~'));
        if (!banner.startsWith(pub + "/") || !inter.startsWith(pub + "/")) {
            throw new AdmobPolicyException("ID застосунку і блоків оголошень у admob.properties належать різним видавцям "
                    + "(частина до ~ і / має збігатися).");
        }
        if (TEST_PUBLISHER.equals(pub)) {
            throw new AdmobPolicyException("-Pproduction=true, але в admob.properties тестові ID Google.");
        }
        if (banner.equals(inter)) {
            throw new AdmobPolicyException(KEY_BANNER + " і " + KEY_INTERSTITIAL + " однакові: потрібні два різні рекламні блоки "
                    + "(банер і міжсторінковий, обидва типу показу «Стандартний»).");
        }
        return new AdmobIds(app, banner, inter, true);
    }

    private static String value(Properties p, String key) {
        String v = p.getProperty(key);
        return v == null ? "" : v.trim();
    }

    /**
     * Перевірка фактичного значення в зібраному артефакті (маніфест, BuildConfig).
     * Повертає мітку «тестовий»/«бойовий»; кидає помилку без друку значень.
     */
    public static String verify(String what, String variant, String actual, AdmobIds expected, String expectedValue) {
        if (actual == null || actual.isEmpty()) {
            throw new AdmobPolicyException(what + " у " + variant + " не знайдено");
        }
        if (!actual.equals(expectedValue)) {
            throw new AdmobPolicyException(what + " у " + variant + " не збігається з очікуваним ("
                    + label(expected.production) + ")");
        }
        boolean isTest = actual.startsWith(TEST_PUBLISHER);
        if (expected.production == isTest) {
            throw new AdmobPolicyException(what + " у " + variant + ": очікувався "
                    + label(expected.production) + ", а знайдено " + label(!isTest));
        }
        return label(expected.production);
    }

    public static String label(boolean production) {
        return production ? "бойовий" : "тестовий";
    }

    /** Набір ID. toString() навмисно не показує значень. */
    public static final class AdmobIds {
        public final String appId;
        public final String banner;
        public final String interstitial;
        public final boolean production;

        AdmobIds(String appId, String banner, String interstitial, boolean production) {
            this.appId = appId;
            this.banner = banner;
            this.interstitial = interstitial;
            this.production = production;
        }

        public String label() {
            return AdmobIdPolicy.label(production);
        }

        @Override
        public String toString() {
            return "AdmobIds(" + label() + ")";
        }
    }

    /** Помилка правила AdMob; повідомлення без значень ID. */
    public static final class AdmobPolicyException extends RuntimeException {
        public AdmobPolicyException(String message) {
            super("AdMob: " + message);
        }
    }
}
