package io.github.chengboonrong.dashcove.checker;

import java.util.Arrays;
import java.util.List;

final class Support {
    enum Verdict { READY, VERSION, ARCH, BOTH, LEGACY, UNKNOWN }
    static Verdict evaluate(int sdk, String[] all, String[] wide, String[] narrow) {
        if (sdk < 26) return Verdict.LEGACY;
        if (all == null || wide == null || narrow == null || all.length == 0) return Verdict.UNKNOWN;
        List<String> advertised = Arrays.asList(all);
        List<String> families = new java.util.ArrayList<>(Arrays.asList(wide));
        families.addAll(Arrays.asList(narrow));
        if (!advertised.containsAll(families) || !families.containsAll(advertised)
                || advertised.contains("arm64-v8a") != Arrays.asList(wide).contains("arm64-v8a")) {
            return Verdict.UNKNOWN;
        }
        boolean arm64 = advertised.contains("arm64-v8a");
        if (sdk < 28) return arm64 ? Verdict.VERSION : Verdict.BOTH;
        return arm64 ? Verdict.READY : Verdict.ARCH;
    }
}
