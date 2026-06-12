package com.github.houbb.nlp.hanzi.similar.support.data;

import com.github.houbb.heaven.util.io.StreamUtil;
import com.github.houbb.heaven.util.lang.StringUtil;
import com.github.houbb.nlp.hanzi.similar.api.IHanziData;
import com.github.houbb.nlp.hanzi.similar.constant.HanziSimilarDataConst;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 用户自定义数据
 * @author binbin.hou
 * @since 1.0.0
 */
public class UserDefineData implements IHanziData<Double> {

    private static final Map<String, Double> MAP;

    private static final List<WildcardRule> WILDCARD_RULES;

    static {
        List<String> lines = StreamUtil.readAllLines(HanziSimilarDataConst.USER_DEFINE);
        MAP = new HashMap<>(lines.size());
        WILDCARD_RULES = new ArrayList<>();

        for(String line : lines) {
            String[] strings = line.split(StringUtil.BLANK);
            String pattern = strings[0];
            Double score = Double.valueOf(strings[1]);
            
            if (isWildcardPattern(pattern)) {
                WILDCARD_RULES.add(new WildcardRule(Pattern.compile(pattern), score));
            } else {
                MAP.put(pattern, score);
            }
        }
    }

    private static boolean isWildcardPattern(String pattern) {
        return pattern.contains(".*") || pattern.contains(".") 
                || pattern.contains("*") || pattern.contains("+")
                || pattern.contains("?") || pattern.contains("^")
                || pattern.contains("$") || pattern.contains("[")
                || pattern.contains("]") || pattern.contains("(")
                || pattern.contains(")") || pattern.contains("|");
    }

    @Override
    public Map<String, Double> dataMap() {
        return MAP;
    }

    public List<WildcardRule> wildcardRules() {
        return WILDCARD_RULES;
    }

    public static class WildcardRule {
        private final Pattern pattern;
        private final double score;

        public WildcardRule(Pattern pattern, double score) {
            this.pattern = pattern;
            this.score = score;
        }

        public Pattern pattern() {
            return pattern;
        }

        public double score() {
            return score;
        }
    }

}
