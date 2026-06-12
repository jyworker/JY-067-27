package com.github.houbb.nlp.hanzi.similar.core;

import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.support.data.UserDefineData;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 汉字相似度算法核心实现
 * @author binbin.hou
 * @since 1.0.0
 */
public class HanziSimilar implements IHanziSimilar {

    /**
     * 相似度
     *
     * @param context 上下文
     * @return 结果
     * @since 1.0.0
     */
    @Override
    public double similar(final IHanziSimilarContext context, String charOne, String charTwo) {
        //1. 是否相同
        if(charOne.equals(charTwo)) {
            return 1.0;
        }

        //2. 是否用户自定义（精确匹配优先）
        Map<String, Double> defineMap = context.userDefineData().dataMap();
        String defineKey = charOne+charTwo;
        if(defineMap.containsKey(defineKey)) {
            return defineMap.get(defineKey);
        }

        //2.1 用户自定义通配符匹配
        if(context.userDefineData() instanceof UserDefineData) {
            UserDefineData userDefineData = (UserDefineData) context.userDefineData();
            List<UserDefineData.WildcardRule> wildcardRules = userDefineData.wildcardRules();
            if(wildcardRules != null && !wildcardRules.isEmpty()) {
                String bushouOne = context.bushouData().dataMap().get(charOne);
                String bushouTwo = context.bushouData().dataMap().get(charTwo);
                
                for(UserDefineData.WildcardRule rule : wildcardRules) {
                    Pattern pattern = rule.pattern();
                    if(bushouOne != null && bushouTwo != null) {
                        if(pattern.matcher(bushouOne).matches() 
                                && pattern.matcher(bushouTwo).matches()) {
                            return rule.score();
                        }
                    }
                }
            }
        }

        //3. 通过权重计算获取
        //3.1 四角编码
        IHanziSimilar sijiaoSimilar = context.sijiaoSimilar();
        double sijiaoScore = sijiaoSimilar.similar(context, charOne, charTwo);

        //3.2 结构
        IHanziSimilar jiegouSimilar = context.jiegouSimilar();
        double jiegouScore = jiegouSimilar.similar(context, charOne, charTwo);

        //3.3 部首
        IHanziSimilar bushouSimilar = context.bushouSimilar();
        double bushouScore = bushouSimilar.similar(context, charOne, charTwo);

        //3.4 笔画
        IHanziSimilar biahuashuSimilar = context.bihuashuSimilar();
        double bihuashuScore = biahuashuSimilar.similar(context, charOne, charTwo);

        //3.5 拼音
        IHanziSimilar pinyinSimilar = context.pinyinSimilar();
        double pinyinScore = pinyinSimilar.similar(context, charOne, charTwo);

        //3.6 拆字
        IHanziSimilar chaiziSimiar = context.chaiziSimiar();
        double chaiziScore = chaiziSimiar.similar(context, charOne, charTwo);

        //4. 计算总分
        double totalScore = sijiaoScore
                + jiegouScore
                + bushouScore
                + bihuashuScore
                + pinyinScore
                + chaiziScore;
        //4.1 避免浮点数比较问题
        if(totalScore <= 0) {
            return 0;
        }

        //4.2 正则化
        double limitScore = context.sijiaoRate()
                + context.jiegouRate()
                + context.bushouRate()
                + context.bihuashuRate()
                + context.pinyinRate()
                + context.chaiziRate();

        return totalScore / limitScore;
    }

}
