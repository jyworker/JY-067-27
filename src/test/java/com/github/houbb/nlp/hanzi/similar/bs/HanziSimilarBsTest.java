package com.github.houbb.nlp.hanzi.similar.bs;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author binbin.hou
 * @since 1.0.0
 */
public class HanziSimilarBsTest {

    @Test
    public void simpleTest() {
        double rate = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                // 初始化
                .init()
                .similar('末', '未');

        System.out.println(rate);
    }

    @Test
    public void userDefineExactMatchTest() {
        double rate = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init()
                .similar('入', '人');

        System.out.println("入-人 相似度: " + rate);
        Assert.assertEquals(0.9, rate, 0.0001);
    }

    @Test
    public void wildcardMatchShuiTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        double rate1 = bs.similar('江', '河');
        System.out.println("江-河 相似度: " + rate1);
        Assert.assertEquals(0.8, rate1, 0.0001);

        double rate2 = bs.similar('湖', '海');
        System.out.println("湖-海 相似度: " + rate2);
        Assert.assertEquals(0.8, rate2, 0.0001);

        double rate3 = bs.similar('江', '海');
        System.out.println("江-海 相似度: " + rate3);
        Assert.assertEquals(0.8, rate3, 0.0001);
    }

    @Test
    public void wildcardMatchMuTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        double rate1 = bs.similar('木', '林');
        System.out.println("木-林 相似度: " + rate1);
        Assert.assertEquals(0.7, rate1, 0.0001);

        double rate2 = bs.similar('机', '权');
        System.out.println("机-权 相似度: " + rate2);
        Assert.assertEquals(0.7, rate2, 0.0001);
    }

    @Test
    public void exactMatchPriorityTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        double rate = bs.similar('入', '人');
        System.out.println("入-人 相似度（精确匹配优先）: " + rate);
        Assert.assertEquals(0.9, rate, 0.0001);
    }

    @Test
    public void noWildcardMatchTest() {
        HanziSimilarBs bs = HanziSimilarBs.newInstance()
                .jiegouRate(10)
                .sijiaoRate(8)
                .bushouRate(6)
                .bihuashuRate(2)
                .pinyinRate(1)
                .chaiziRate(8)
                .init();

        double rate = bs.similar('江', '木');
        System.out.println("江-木 相似度（无通配匹配）: " + rate);
        Assert.assertTrue(rate < 0.7);
    }

}
