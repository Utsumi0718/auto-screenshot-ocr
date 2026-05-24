package com.example.ocr;
import net.sourceforge.tess4j.Tesseract;          // 画像から文字を読み取る（OCR）メイン機能のクラス
import net.sourceforge.tess4j.TesseractException; // 文字読み取り中にエラーが起きたことを伝えるためのクラス

import java.awt.color.ColorSpace;                 // 色の空間（モノクロ、RGBなど）を定義するためのクラス
import java.awt.image.BufferedImage;              // 読み込んだ画像データをメモリ上に保持するためのクラス
import java.awt.image.ColorConvertOp;             // 画像の色を変換（例：カラーを白黒にする）するためのクラス
import java.io.File;                              // ファイルやフォルダのパス（場所）を扱うためのクラス
import javax.imageio.ImageIO;                     // 画像ファイルを読み込んだり保存したりするためのクラス
import java.io.IOException;

/**
 *[クラスの役割]
 * - 画像から文字情報を読み取る「知能・解析担当」のクラスです。
 * - Tess4J（Tesseract OCR の Java ラッパー）を利用して、画像ファイルの中に書かれている文字だけでなく、
 * - その文字が画面の「どの位置（座標）」にあるかという情報を含んだ HOCR形式 のデータを抽出します。
 * [改善ポイント] 03-21
 * - 解析前に画像を白黒（グレースケール）にするロジックを挟み、OCRの精度を底上げします。
 */

public class OcrService {

  // --- Tesseract Page Segmentation Mode (PSM) 定数群 ---

  public static final int PS_ORIENTATION_ONLY = 0; // 0: 方向とスクリプト判定のみ（文字は読まない
  public static final int PS_AUTO_OSD = 1; // 1: 自動レイアウト解析（向きの自動判定 OSD 付き）
  public static final int PS_AUTO = 3; // 3: 完全自動レイアウト解析（標準的な書籍に最適）
  public static final int PS_SINGLE_COLUMN = 4; // 4: 1列のテキストとして扱う（表形式など）
  public static final int PS_SINGLE_BLOCK = 6; // 6: 単一の均一なテキストブロックとして扱う
  public static final int PS_SINGLE_LINE = 7; // 7: 単一のライン（1行だけ）として扱う */

  private final Tesseract tesseract;

  public OcrService(Tesseract tesseract) {
    this.tesseract = tesseract;
    this.tesseract.setPageSegMode(PS_AUTO); //完全自動レイアウト解析モードを使用
  }

  /**
   * 画像ファイルから HOCR 形式のテキスト（座標情報付き）を抽出する
   */
  public String extractHocr(File imageFile) {
    try {
      // 1. 画像ファイルをメモリ上に読み込む
       BufferedImage rawImage = ImageIO.read(imageFile);
      if(rawImage == null){
        throw new IOException("画像データが空です（読み込み失敗）: " + imageFile.getName());
      }

      // 2. 画像をOCRが読み取りやすいように白黒（グレースケール）へ加工
      BufferedImage processedImage = preprocessImage(rawImage);

      // 3. HOCR形式で出力するための設定
      tesseract.setVariable("tessedit_create_hocr", "1");

      // 4. 解析実行
      return tesseract.doOCR(processedImage);

    } catch (IOException e) {
      // ファイルの読み書き（I/O）に関するエラー
      throw new RuntimeException("画像ファイルの読み込みに失敗しました: " + imageFile.getName(), e);
    } catch (TesseractException e){
      // Tesseract OCRエンジン特有のエラー
      throw new RuntimeException("OCR解析中にエラーが発生しました: " + imageFile.getName(), e);
    }
  }

  /**
   * 画像をOCRが読み取りやすい「白黒（グレースケール）」に加工します。
   * カラー情報のノイズを取り除くことで、文字認識の精度（コントラスト）を向上させます。
   */
  private BufferedImage preprocessImage(BufferedImage src){
    //出力先となる「空の白黒キャンバス」を、元の画像と同じサイズで用意します
    // TYPE_BYTE_GRAY は、白から黒までの灰色の階調で表現する形式です
    BufferedImage dest = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_BYTE_GRAY);

    // 2. 「カラー画像をグレースケールに変換する」という加工ルール（Operation）を作ります
    ColorConvertOp op = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null);

    // 3. 元の画像（src）にルール（op）を適用し、白黒キャンバス（dest）に描き込みます
    op.filter(src, dest);

    return dest;
  }
}