package com.example.pdf;

import com.example.util.FileUtil;                             // ファイル名のお掃除（サニタイズ）用自作ツール
import org.apache.pdfbox.pdmodel.PDDocument;                 // PDFファイルそのものを扱うクラス
import org.apache.pdfbox.pdmodel.PDPage;                     // PDFの中の「ページ」を扱うクラス
import org.apache.pdfbox.pdmodel.PDPageContentStream;        // ページに文字や絵を書くための「ペン」のようなクラス
import org.apache.pdfbox.pdmodel.common.PDRectangle;         // ページのサイズ（横幅・高さ）を定義するクラス
import org.apache.pdfbox.pdmodel.font.PDType0Font;           // 日本語などを表示するためのフォントを扱うクラス
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject; // 画像データをPDF形式で扱うためのクラス
import org.apache.pdfbox.pdmodel.graphics.state.RenderingMode;  // 文字を透明にするなどの「描き方」を設定するクラス

import java.io.File;                                         // ファイル操作用
import java.io.IOException;                                  // 読み書きエラー（例外）を扱う用
import java.io.InputStream;                                  // 外部ファイル（フォントなど）を読み込む用
import java.util.Map;                                        // 画像とOCR結果のセットを管理する用
import java.util.regex.Matcher;                              // 正規表現で文字を探し出す用
import java.util.regex.Pattern;                              // 正規表現のパターンを保持する用

/**
 *[クラスの役割]
 * - 撮影した画像と OCR で解析したテキストを合体させ、一つの PDF を生成する「製本・仕上げ担当」です。
 * - 特徴的なのは、画像の背後に「透明なテキスト」を配置する技術です。これにより、
 * - 見た目は「元の画像そのもの」でありながら、文字を選択したり検索したりできる
 * - 高機能な PDF（透明テキスト付きPDF）を実現します。
 * [改善]：03-21
 * 画像と OCR テキストを合体させ、検索可能な「透明テキスト付きPDF」を生成します。
 */

public class PdfService {

  // --- 定数の定義：プログラムの中で使い回す決まり文句 ---
  private static final String FONT_PATH = "fonts/NotoSansJP-Regular.ttf"; // 使用する日本語フォントの場所
  private static final String PDF_EXTENSION = ".pdf";                     // PDFファイルの拡張子

  // HOCR(HTML形式のOCR結果)から「単語の座標(bbox)」と「中身の文字」を抜き出すための言葉（正規表現）
  private static final String HOCR_WORD_REGEX = "<span class='ocrx_word'[^>]*title='bbox (\\d+) (\\d+) (\\d+) (\\d+)[^>]*>(.*?)</span>";
  private static final Pattern HOCR_PATTERN = Pattern.compile(HOCR_WORD_REGEX); // 正規表現を事前に準備（高速化）
  private static final String HTML_TAG_REGEX = "<[^>]*>";                      // 文字から余計なHTMLタグを消すためのパターン

  // PDFの細かい設定
  private static final float MIN_FONT_SIZE = 1.0f;                             // 最小フォントサイズ（小さすぎエラー防止）
  private static final float ORIGIN_POINT = 0.0f;                              // 座標の起点（0）

  /**
   * 複数の画像とHOCRデータを1つのPDFにまとめます。
   */
  public void createSearchablePdf(Map<File, String> imageHocrMap, String outputPath) throws IOException {
    // データが空っぽなら何もしない
    if (imageHocrMap == null || imageHocrMap.isEmpty()) return;

    // 1. 新しいPDFドキュメントを作成（try句を使うことで最後に自動で閉じてくれる）
    try (PDDocument document = new PDDocument()) {

      // 2. 日本語フォントを読み込む
      try (InputStream fontStream = getClass().getClassLoader().getResourceAsStream(FONT_PATH)) {
        if (fontStream == null) throw new IOException("フォントが見つかりません: " + FONT_PATH);
        PDType0Font font = PDType0Font.load(document, fontStream); // PDFにフォントを登録

        // 3. 画像の枚数分だけループしてページを作る
        for (Map.Entry<File, String> entry : imageHocrMap.entrySet()) {
          addPageToDocument(document, font, entry.getKey(), entry.getValue());
        }
      }
      // 4. 指定された保存先にPDFを書き出す
      document.save(outputPath);
    }
  }

  /**
   * OCRで読み取ったタイトルを「ファイル名として使っても大丈夫な文字」に加工して、保存パスを作ります。
   */
  public String generateSafeOutputPath(File directory, String rawTitle) {
    String cleanName = FileUtil.sanitizeFileName(rawTitle);           // 特殊記号などを取り除く
    return new File(directory, cleanName + PDF_EXTENSION).getAbsolutePath(); // 「フォルダ/ファイル名.pdf」を返す
  }

  /**
   * PDFに新しいページを1枚追加し、画像とその上に透明テキストを配置します。
   */
  private void addPageToDocument(PDDocument document, PDType0Font font, File imageFile, String hocr) throws IOException {
    // 画像ファイルをPDF用のオブジェクトに変換
    PDImageXObject pdImage = PDImageXObject.createFromFileByExtension(imageFile, document);

    // 画像と同じサイズのページを作成
    PDRectangle pageSize = new PDRectangle(pdImage.getWidth(), pdImage.getHeight());
    PDPage page = new PDPage(pageSize);
    document.addPage(page); // ドキュメントにページを追加

    // ページに中身を書き込むための「ペン(Stream)」を準備
    try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
      // 1. まず背景として画像を描く
      contentStream.drawImage(pdImage, ORIGIN_POINT, ORIGIN_POINT, pageSize.getWidth(), pageSize.getHeight());

      // 2. 次にその上に文字を乗せていく
      contentStream.beginText(); // テキストモード開始

      // 重要：文字を透明にする設定（RenderingMode.NEITHER = 塗りつぶさないし枠線も書かない）
      contentStream.setRenderingMode(RenderingMode.NEITHER);

      // HOCRデータを解析して、正しい位置に文字を配置する
      parseAndAddText(contentStream, font, hocr, pageSize.getHeight());

      contentStream.endText(); // テキストモード終了
    }
  }

  /**
   * HOCR（HTML）を解析して、単語の座標を計算し、PDF上に配置する処理です。
   */
  private void parseAndAddText(PDPageContentStream stream, PDType0Font font, String hocr, float pageHeight) throws IOException {
    Matcher matcher = HOCR_PATTERN.matcher(hocr); // 文字探し開始

    // 正規表現の「何番目のカッコか」を分かりやすく定義
    final int GROUP_X0 = 1;   // 左のX座標
    final int GROUP_Y0 = 2;   // 上のY座標
    final int GROUP_Y1 = 4;   // 下のY座標
    final int GROUP_TEXT = 5; // 単語の中身

    // 見つかった単語の数だけ繰り返す
    while (matcher.find()) {
      int x0 = Integer.parseInt(matcher.group(GROUP_X0)); // 文字の左端
      int y0 = Integer.parseInt(matcher.group(GROUP_Y0)); // 文字の上端
      int y1 = Integer.parseInt(matcher.group(GROUP_Y1)); // 文字の下端

      // 文字列の中から余計なHTMLタグを消して、前後の空白を詰める
      String text = matcher.group(GROUP_TEXT).replaceAll(HTML_TAG_REGEX, "").strip();
      if (text.isEmpty()) continue; // 文字が空なら次へ

      // 文字の高さ（y1 - y0）をフォントサイズにする
      float fontSize = Math.max(MIN_FONT_SIZE, (float) (y1 - y0));
      stream.setFont(font, fontSize); // ペンにフォントと大きさをセット

      // PDFの座標変換（PDFは「左下」が0,0、HOCRは「左上」が0,0なので上下をひっくり返す計算）
      float xOffset = (float) x0;
      float yOffset = pageHeight - (float) y1;

      // 文字を書く場所にペンを移動
      stream.newLineAtOffset(xOffset, yOffset);

      try {
        stream.showText(text); // 文字を書く（実際には透明で見えないが、検索はできる）
      } catch (IllegalArgumentException e) {
        // フォントが対応していない特殊文字などが来た場合は、エラーにせず無視して進む
      }

      // 次の文字の位置がズレないように、ペンの位置を元の場所（0,0）にリセット
      stream.newLineAtOffset(-xOffset, -yOffset);
    }
  }
}