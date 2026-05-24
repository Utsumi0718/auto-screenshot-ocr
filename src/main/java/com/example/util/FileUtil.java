package com.example.util;

import java.util.regex.Pattern;

/**
 * [クラスの役割]
 * - ファイル名やパスに関する「安全策」を一手に引き受けるユーティリティです。
 * - OCRの誤認識で生まれた怪しい文字列を、OSが受け付ける安全な名前に浄化（サニタイズ）します。
 */
public class FileUtil {

    // --- 定数の定義 ---
    // OSでファイル名に使えない禁止文字（\ / : * ? " < > |）と制御文字を定義
    private static final String FORBIDDEN_CHARS_REGEX = "[\\\\/:*?\"<>|\\x00-\\x1f\\x7f]";
    // 正規表現を事前にコンパイルして、使い回せるようにする（高速化）
    private static final Pattern FORBIDDEN_CHARS_PATTERN = Pattern.compile(FORBIDDEN_CHARS_REGEX);

    // 文字を置き換える際の代替文字
    private static final String REPLACEMENT_CHAR = "_";
    // 名前が空っぽだった場合のデフォルト名
    private static final String DEFAULT_FILENAME = "untitled";

    /**
     * 不適切な文字を「_」に置き換え、安全なファイル名を生成します。
     */
    public static String sanitizeFileName(String fileName) {
        // 1. もし名前が空っぽ（nullや空白）なら、デフォルトの「untitled」を返す
        if (fileName == null || fileName.isBlank()) {
            return DEFAULT_FILENAME;
        }

        // 2. 禁止文字のパターンに一致する部分をすべて「_」に置き換える
        // 3. 前後の余計な空白をカット（trim）して返す
        return FORBIDDEN_CHARS_PATTERN.matcher(fileName)
                .replaceAll(REPLACEMENT_CHAR)
                .trim();
    }
}
