# 扩展汉字相似度通配符功能

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-27

---

**User**

扩展用户自定义相似度功能：支持在  hanzi_similar_define.txt  中使用通配符模式，如  氵.* 0.8  表示所有三点水旁的汉字之间相似度默认为 0.8。要求在  HanziSimilar.similar()  中优先匹配精确规则，再匹配通配规则。

**Assistant**

现在我已经理解了代码结构。让我更新 todo 列表并开始实现通配符模式支持。

**设计思路：**
1. 在 `UserDefineData` 中区分精确规则和通配规则，通配规则编译为 `Pattern`
2. 在 `HanziSimilar.similar()` 中优先匹配精确规则，再匹配通配规则
3. 通配规则匹配逻辑：检查两个汉字的部首是否都匹配该通配模式

现在我来添加测试用例，验证通配符功能：


所有测试都通过了！让我再运行完整的测试套件，确保没有破坏其他功能：

所有测试都通过了！让我运行诊断检查确保代码没有问题：



## 实现完成总结

已成功扩展用户自定义相似度功能，支持在 `hanzi_similar_define.txt` 中使用通配符模式。

### 修改的文件

**1. [UserDefineData.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-27/src/main/java/com/github/houbb/nlp/hanzi/similar/support/data/UserDefineData.java)**
- 新增 `WILDCARD_RULES` 静态列表存储通配规则
- 新增 `isWildcardPattern()` 方法，通过检测正则特殊字符（`.*`、`+`、`?`、`^`、`$` 等）判断是否为通配符模式
- 新增 `wildcardRules()` 方法获取通配规则列表
- 新增 `WildcardRule` 内部类，封装编译后的 `Pattern` 和相似度 `score`

**2. [HanziSimilar.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-27/src/main/java/com/github/houbb/nlp/hanzi/similar/core/HanziSimilar.java#L39-L57)**
- 在 `similar()` 方法中新增通配符匹配逻辑（第 39-57 行）
- **匹配顺序**：优先匹配精确规则 → 再匹配通配规则 → 最后走权重计算
- 通配规则匹配逻辑：获取两个汉字的部首，检查是否**都**匹配该通配模式，匹配则返回对应相似度

**3. [hanzi_similar_define.txt](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-27/src/test/resources/hanzi_similar_define.txt)**（测试资源）
- 新增通配符规则示例：
  ```
  氵.* 0.8
  木.* 0.7
  ```

**4. [HanziSimilarBsTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-27/src/test/java/com/github/houbb/nlp/hanzi/similar/bs/HanziSimilarBsTest.java)**
- 新增 5 个测试用例验证功能正确性

### 测试结果

```
Tests run: 13, Failures: 0, Errors: 0, Skipped: 1
```

所有测试通过，包括：
- ✅ 精确规则匹配（入-人 → 0.9）
- ✅ 三点水旁通配规则（江-河、湖-海、江-海 → 0.8）
- ✅ 木字旁通配规则（木-林、机-权 → 0.7）
- ✅ 精确规则优先于通配规则
- ✅ 不匹配通配规则时走正常权重计算（江-木 → 0.038）

### 使用说明

在 `hanzi_similar_define.txt` 中，规则格式为：
```
<模式> <相似度>
```

- **精确规则**：两个汉字直接组合，如 `入人 0.9`
- **通配规则**：使用正则表达式匹配汉字部首，如 `氵.* 0.8` 表示所有三点水旁的汉字之间相似度为 0.8

匹配时**精确规则优先级高于通配规则**。

---

