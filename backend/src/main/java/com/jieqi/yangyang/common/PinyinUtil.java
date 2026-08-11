package com.jieqi.yangyang.common;

import net.sourceforge.pinyin4j.PinyinHelper;
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType;
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat;
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType;
import net.sourceforge.pinyin4j.format.exception.BadHanyuPinyinOutputFormatCombination;

/** 汉字拼音工具（pinyin4j） */
public final class PinyinUtil {

    private static final HanyuPinyinOutputFormat FORMAT = new HanyuPinyinOutputFormat();

    static {
        FORMAT.setCaseType(HanyuPinyinCaseType.LOWERCASE);
        FORMAT.setToneType(HanyuPinyinToneType.WITHOUT_TONE);
    }

    private PinyinUtil() {
    }

    /** 全拼（不带声调），如 白术 → baizhu；非汉字原样保留 */
    public static String fullPinyin(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                try {
                    String[] p = PinyinHelper.toHanyuPinyinStringArray(c, FORMAT);
                    if (p != null && p.length > 0) {
                        sb.append(p[0]);
                        continue;
                    }
                } catch (BadHanyuPinyinOutputFormatCombination ignored) {
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /** 首字母缩写，如 白术 → bz */
    public static String initials(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                try {
                    String[] p = PinyinHelper.toHanyuPinyinStringArray(c, FORMAT);
                    if (p != null && p.length > 0) {
                        sb.append(p[0].charAt(0));
                        continue;
                    }
                } catch (BadHanyuPinyinOutputFormatCombination ignored) {
                }
            }
        }
        return sb.toString();
    }
}
