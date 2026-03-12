package com.literatureresearch.topic;

import com.literatureresearch.topic.dto.KeywordParseResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * F1 主题解析服务 - 从调研主题中提取检索关键词
 */
@Service
public class TopicParseService {

    private static final Logger logger = LoggerFactory.getLogger(TopicParseService.class);

    private static final int MIN_KEYWORDS = 3;
    private static final int MAX_KEYWORDS = 10;
    private static final int MIN_KEYWORD_LENGTH = 2;

    private static final Set<String> STOP_WORDS_CN = Set.of(
            "的", "在", "是", "和", "与", "及", "或", "等", "之", "中", "对", "于", "从", "到",
            "研究", "应用", "方法", "分析", "综述", "进展", "发展", "基于", "关于"
    );

    private static final Set<String> STOP_WORDS_EN = Set.of(
            "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
            "by", "from", "as", "is", "was", "are", "were", "be", "been", "being"
    );

    private static final Pattern SPLIT_PATTERN = Pattern.compile("[\\s,，。；、；：:；\\-在的与及等中对于]+");

    /**
     * 解析主题，生成 3-10 个有效关键词
     */
    public KeywordParseResponse parseKeywords(String topic) {
        if (topic == null || topic.isBlank()) {
            return KeywordParseResponse.builder()
                    .topic(topic)
                    .keywords(List.of())
                    .build();
        }

        List<String> rawTerms = Arrays.stream(SPLIT_PATTERN.split(topic.trim()))
                .map(String::trim)
                .filter(s -> s.length() >= MIN_KEYWORD_LENGTH)
                .collect(Collectors.toList());

        Set<String> keywords = new LinkedHashSet<>();
        boolean isMainlyChinese = topic.chars().anyMatch(c -> c >= 0x4E00 && c <= 0x9FFF);

        for (String term : rawTerms) {
            if (keywords.size() >= MAX_KEYWORDS) break;
            String lower = term.toLowerCase();
            if (isMainlyChinese) {
                if (!STOP_WORDS_CN.contains(term) && term.length() >= 2) {
                    keywords.add(term);
                }
            } else {
                if (!STOP_WORDS_EN.contains(lower) && term.length() >= 2) {
                    keywords.add(term);
                }
            }
        }

        // 若提取不足，使用原始分词补充
        if (keywords.size() < MIN_KEYWORDS) {
            for (String term : rawTerms) {
                if (keywords.size() >= MAX_KEYWORDS) break;
                if (term.length() >= MIN_KEYWORD_LENGTH) {
                    keywords.add(term);
                }
            }
        }

        List<String> result = new ArrayList<>(keywords);
        if (result.size() > MAX_KEYWORDS) {
            result = result.subList(0, MAX_KEYWORDS);
        }

        logger.info("Parsed topic '{}' into {} keywords: {}", topic, result.size(), result);

        return KeywordParseResponse.builder()
                .topic(topic)
                .keywords(result)
                .build();
    }
}
