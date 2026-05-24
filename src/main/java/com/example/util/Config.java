package com.example.util;

import java.io.File;

/**
 *[クラスの役割]
 * - アプリケーションの動作に必要な「外部依存の設定値」を保持する不変のデータクラス（レコード）です。
 * - 現在は主に、OCRエンジン（Tesseract）が文字認識を行うために不可欠な「学習データ」の所在を
 * - プログラム全体に伝える役割を担っています。
 * [改善]：03-19
 * - 生成時に「パスが実在するか」までチェックし、不正な設定値のまま
 * - プログラムが進むのを水際で防ぎます
 */

public record Config(
        // Tesseract OCR の学習データ（言語データ等）が格納されているディレクトリのパス
        // ※ "tessdata" という名称はライブラリの仕様による固定名称です。
        String tessdataPath
) {
    public Config{
        if (tessdataPath == null || tessdataPath.isBlank()) {
            throw new IllegalArgumentException("tessdata.path が設定されていません。");
        }

        // 追加：物理的なディレクトリが存在するかチェック
        File dir = new File(tessdataPath);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IllegalArgumentException("指定された tessdata パスが存在しないか、ディレクトリではありません: " + tessdataPath);
        }
    }


}