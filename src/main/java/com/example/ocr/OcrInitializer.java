package com.example.ocr;

import net.sourceforge.tess4j.Tesseract; // 画像からテキストを抽出（文字認識）するためのクラス


/**
 *[クラスの役割]
 * - Tesseract OCR エンジン（画像から文字を読み取るソフトウェア）を
 * - 使える状態にセットアップする「準備担当」のクラスです。
 * - 言語設定や辞書データの場所を指定し、システム全体で使い回せる「初期化済みエンジン」を生成します。
 */

public class OcrInitializer {

  /**
   * Tesseract インスタンスを初期化して返す
   *
   * @param tessdataPath tessdata フォルダのパス（必須）
   * @return 初期化済みの Tesseract オブジェクト
   * @throws IllegalArgumentException tessdataPath が null または空文字の場合
   */
  public Tesseract initializeOcr(String tessdataPath) {

    // tessdataPath の基本チェック（null または空文字はエラー）
    if (tessdataPath == null || tessdataPath.isBlank()) {
      throw new IllegalArgumentException(
          "tessdataPath が null または空です。application.properties を確認してください"
      );
    }

    System.out.println("TESSDATA PATH = " + tessdataPath); // デバッグ用にパスを出力（必要ならログに置き換える）
    Tesseract tesseract = new Tesseract(); // Tesseract インスタンス生成
    tesseract.setDatapath(tessdataPath); // 学習データのパスを設定（tessdata フォルダを指す）
    tesseract.setLanguage("jpn"); // 使用する言語を日本語に設定（jpn.traineddata が必要）

    return tesseract; // 初期化済みインスタンスを返す
  }
}
