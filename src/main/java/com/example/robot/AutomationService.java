package com.example.robot;

import java.awt.*;                // Robot, Rectangle, BufferedImage などを使うためのパッケージ
import java.awt.image.BufferedImage;
import java.io.File;               // 保存先の「ファイル名」や「場所」を指定するため
import java.io.IOException;        // ファイルの保存に失敗した時のエラー用
import javax.imageio.ImageIO;      // 画像データを実際に「ファイルとして書き出す」ため

/**
 * [クラスの役割]
 * - 指定された範囲の撮影とキー操作に専念する「実行部隊」です。
 * - 引数で渡された範囲（現在は全画面）を忠実に撮影し、ファイルとして保存します。
 */
public class AutomationService {

  private final Robot robot; // OSに対して入力信号を送るための心臓部
  private final File outputDir; // 撮影した画像を一時的に保存するフォルダ

  /**
   * コンストラクタ（初期化）
   */
  public AutomationService(File outputDir) throws AWTException, IOException {
    this.robot = new Robot();
    this.outputDir = outputDir;

    if (!this.outputDir.exists() && !this.outputDir.mkdirs()) {
      throw new IOException("保存先フォルダを作成できませんでした: " + outputDir.getAbsolutePath());
    }
  }

  /**
   * 【安定版】指定された範囲を撮影し、そのまま保存するメソッド
   * * @param area 撮影したい範囲（Rectangle）。現在は全画面が渡されます。
   * @param index ファイル名に付ける連番。
   */
  public void captureArea(Rectangle area, int index) throws IOException {
    // 1. Robotを使用して、指定された範囲を画像として取り込む
    // ここでは余計なリサイズ加工を行わず、OSが返したピクセルデータをそのまま保持します。
    BufferedImage capturedImage = robot.createScreenCapture(area);

    // 2. 保存するファイル名を生成（例：image_001.png）
    String fileName = String.format("image_%03d.png", index);
    File outputFile = new File(outputDir, fileName);

    // 3. 画像データをそのままPNG形式で書き出す
    ImageIO.write(capturedImage, "png", outputFile);
  }

  /**
   * 指定されたキー（SPACEやRIGHT）を物理的に押すメソッド
   */
  public void pressNextPageKey(String keyName) {
    int keyCode = switch (keyName.toUpperCase()) {
      case "RIGHT" -> java.awt.event.KeyEvent.VK_RIGHT;
      case "LEFT" -> java.awt.event.KeyEvent.VK_LEFT;
      case "SPACE" -> java.awt.event.KeyEvent.VK_SPACE;
      default -> throw new IllegalArgumentException("未対応のキー: " + keyName);
    };
    robot.keyPress(keyCode);
    robot.keyRelease(keyCode);
  }
}