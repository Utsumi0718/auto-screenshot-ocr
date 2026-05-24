package com.example;

// --- 自作パッケージの導入：役割ごとに分かれた専門部隊を呼び出す ---
import com.example.cli.CliArguments;       // 入力された引数を運ぶクラス
import com.example.cli.CliArgumentParser; // 引数を解析するクラス
import com.example.robot.AutomationService; // キー入力や撮影を行うクラス
import com.example.ocr.OcrInitializer;    // OCRエンジンの準備をするクラス
import com.example.ocr.OcrService;        // 画像から文字を読み取るクラス
import com.example.ocr.ImageFileFinder;   // 画像ファイルを検索するクラス
import com.example.ocr.TextFileWriter;    // テキスト保存を担当するクラス
import com.example.pdf.PdfService;         // PDF作成を担当するクラス
import com.example.drive.DriveClient;     // Google Drive操作の窓口
import com.example.drive.DriveClientFactory; // Drive操作の「本物か偽物か」を決める工場
import com.example.util.Config;            // 設定値を保持するクラス
import com.example.util.ConfigLoader;      // 設定ファイルを読み込むクラス
import com.example.util.FileUtil;          // ファイル名の整形などを行う便利ツール
import com.example.util.TempFileManager;   // 一時ファイルの掃除を行うツール

// --- 外部・標準ライブラリの導入 ---
import net.sourceforge.tess4j.Tesseract; // OCRエンジン本体
import java.awt.Rectangle;               // 撮影範囲（座標とサイズ）を扱うクラス
import java.awt.AWTException;            // ロボット操作に失敗したときのエラー
import java.io.File;                     // ファイルやフォルダを扱うクラス
import java.io.IOException;              // 読み書き失敗時のエラー
import java.security.GeneralSecurityException; // 認証エラー
import java.util.LinkedHashMap;          // 順番を保持するマップ
import java.util.List;                   // リスト構造
import java.util.Map;                    // キーと値のセット

/**
 * **[指揮官クラス]**
 * ユーザーの指示（引数）を受け取り、撮影・解析・保存の全工程をコントロールします。
 */
public class Main {

    // --- 定数：プログラム内で変わらない「ルール」や「待ち時間」 ---
    private static final int INITIAL_WAIT_SECONDS = 5; // 開始前のカウントダウン秒数
    private static final int SCREENSHOT_WAIT_MS = 1000; // 撮影後の静止時間（1秒）
    private static final int PAGE_TURN_WAIT_MS = 1500;  // ページをめくった後の待ち時間（1.5秒）
    private static final int COUNTDOWN_INTERVAL_MS = 1000; // カウントダウンの間隔（1秒）
    private static final String IMAGE_DIR = "temp_images"; // 画像を一時保存する場所
    private static final String OUTPUT_DIR_NAME = "output"; // 最終成果物を出す場所
    private static final String TXT_EXT = ".txt"; // テキストの拡張子
    private static final String PDF_EXT = ".pdf"; // PDFの拡張子
    private static final String MIME_TYPE_PDF = "application/pdf"; // PDFの形式定義
    private static final String HTML_TAG_REGEX = "<[^>]*>"; // OCR結果からタグを除去する式
    // 特殊文字（&quot;など）を記号に戻すための地図


    private static final Map<String, String> HTML_ENTITIES = Map.of(
            "&quot;", "\"", "&amp;", "&", "&lt;", "<", "&gt;", ">"
    );
    private static final boolean USE_MOCK_DRIVE = false; // 本物のDriveを使うか(false)、テスト用か(true)

    // 指定したミリ秒だけプログラムを一時停止させるメソッド
    private static void waitMs(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("待機中にシステムの割り込みが発生しました", e);
        }
    }

    public static void main(String[] args) {

        // ---------- [0. 準備：引数解析とフォルダ作成] ----------
        // 引数 args を解析して、タイトルやページ数、そして「画角」を cli に格納する
        CliArguments cli = new CliArgumentParser().parse(args);

        // 出力用フォルダを準備する
        File outputDir = new File(OUTPUT_DIR_NAME);
        // フォルダが存在しなければ作成し、失敗した場合はエラーメッセージを出す
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            System.err.println("出力フォルダの作成に失敗しました。");
        }

        // ファイル名として使えない文字（/ など）を安全な文字に置き換える
        String safeTitle = FileUtil.sanitizeFileName(cli.title());
        // 保存するテキストとPDFのフルパス（場所 + 名前 + 拡張子）を決める
        String outputTextPath = new File(outputDir, safeTitle + TXT_EXT).getPath();
        String outputPdfPath = new File(outputDir, safeTitle + PDF_EXT).getPath();

        try {
            // ---------- [1. 撮影フェーズ：ロボットによる自動操作] ----------
            // 【重要】引数で指定された「タスクバーを除いた画角」を撮影範囲として設定する
            Rectangle captureRect = cli.toRectangle();

            // 撮影開始前のカウントダウンを表示
            System.out.println(INITIAL_WAIT_SECONDS + "秒後に撮影を開始します。対象を画面に表示してください...");
            for (int i = INITIAL_WAIT_SECONDS; i > 0; i--) {
                System.out.println(i + "...");
                waitMs(COUNTDOWN_INTERVAL_MS);
            }

            // 画像保存先を指定して、自動操作サービスを起動
            AutomationService automationService = new AutomationService(new File(IMAGE_DIR));

            // 指定されたページ数分、繰り返し撮影を行う
            for (int i = 1; i <= cli.pageCount(); i++) {
                System.out.println("撮影中: " + i + " / " + cli.pageCount());

                // 先ほど決めた captureRect（画角）で画面を切り取る
                automationService.captureArea(captureRect, i);

                waitMs(SCREENSHOT_WAIT_MS); // 撮影後の安定待ち

                // 最後のページでなければ、次のページへ進むキーを押す
                if (i < cli.pageCount()) {
                    automationService.pressNextPageKey(cli.nextPageKey());
                    waitMs(PAGE_TURN_WAIT_MS); // めくった後の表示待ち
                }
            }

            // ---------- [2. 解析フェーズ：OCRによる文字起こし] ----------
            // 設定ファイルを読み込み、OCRエンジンを初期化する
            Config config = ConfigLoader.load();
            Tesseract tesseract = new OcrInitializer().initializeOcr(config.tessdataPath());
            OcrService ocrService = new OcrService(tesseract);
            // 撮影した画像をすべてリストアップする
            List<File> imageFiles = new ImageFileFinder().findImages(IMAGE_DIR);

            // 画像と文字情報をセットで管理するマップ
            Map<File, String> imageHocrMap = new LinkedHashMap<>();
            // すべてのテキストを連結するためのバッファ
            StringBuilder allText = new StringBuilder();

            System.out.println(">>> OCR解析を開始します...");
            for (File image : imageFiles) {
                // 画像から座標情報付きのテキスト（hOCR）を抽出
                String hocr = ocrService.extractHocr(image);
                imageHocrMap.put(image, hocr);
                // HTMLタグを消して純粋なテキストのみにする
                String plainText = hocr.replaceAll(HTML_TAG_REGEX, "");
                // 特殊文字を記号に戻す
                for (Map.Entry<String, String> entity : HTML_ENTITIES.entrySet()) {
                    plainText = plainText.replace(entity.getKey(), entity.getValue());
                }
                // 全文用バッファに追加
                allText.append(plainText.trim()).append("\n");
            }
            // まとめたテキストをファイルに書き出す
            new TextFileWriter().writeToFile(allText.toString(), outputTextPath);
            System.out.println(">>> 検索可能PDFを生成中...");
            // 画像と文字情報を合成して、中身を検索できるPDFを作る
            new PdfService().createSearchablePdf(imageHocrMap, outputPdfPath);

            // クラウド（Google Drive）へのアップロード処理を呼ぶ
            processCloudUpload(cli, outputPdfPath);

        } catch (AWTException | IOException e) {
            // OS操作やファイル操作の失敗をキャッチ
            System.err.println("エラーが発生しました: " + e.getMessage());
        } catch (Exception e) {
            // その他の予期せぬ重大なエラーをキャッチ
            System.err.println("!!! 重大な問題が発生しました: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        } finally {
            // 成功・失敗に関わらず、最後に一時ファイルを削除する
            cleanupTemporaryFiles();
        }
        System.exit(0); // プログラムを正常終了させる
    }

    /**
     * Google Drive へのアップロードと共有設定を行う専門のメソッド
     */
    private static void processCloudUpload(CliArguments cli, String pdfPath) {
        try {
            // 設定に基づいて DriveClient を生成（本物か偽物か）
            DriveClient driveClient = DriveClientFactory.create(cli.folderId(), USE_MOCK_DRIVE);
            if (USE_MOCK_DRIVE) {
                System.out.println("[INFO] Drive操作は Mock モードで動作します");
            }

            // PDFファイルをアップロードし、保存先のファイルIDを受け取る
            String pdfFileId = driveClient.uploadFile(new File(pdfPath), MIME_TYPE_PDF);
            System.out.println("アップロード完了。ID: " + pdfFileId);

            // 引数で指定されたメールアドレスに閲覧権限を与える
            driveClient.shareFile(pdfFileId, cli.shareEmail());
            System.out.println("共有メール送信完了: " + cli.shareEmail());

        } catch (IOException e) {
            System.err.println("!!! アップロード失敗の詳細:");
            e.printStackTrace(); // エラーの場所を詳細に表示
        } catch (GeneralSecurityException e) {
            System.err.println("!!! 認証エラー: credentials.json か APIの有効化を確認してください。");
        } catch (Exception e) {
            System.err.println("!!! クラウド連携中に不明なエラーが発生しました: " + e.getMessage());
        }
    }

    /**
     * 一時フォルダ(temp_images)内の掃除を行う専門のメソッド
     */
    private static void cleanupTemporaryFiles() {
        try {
            // 撮影した一時画像をフォルダごと削除してクリーンにする
            TempFileManager.cleanup(IMAGE_DIR);
            System.out.println("クリーンアップ完了。");
        } catch (Exception e) {
            // ここでの失敗はメイン処理を止めない程度に報告
            System.err.println("クリーンアップ中にエラーが発生しました（ファイルが使用中の可能性があります）。");
        }
    }
}