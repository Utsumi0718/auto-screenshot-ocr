package com.example.ocr;

import java.io.IOException;             // 入出力（読み書き）でエラーが起きたことを伝えるためのクラス
import java.nio.charset.StandardCharsets; // 文字コード（UTF-8など）の標準的な指定方法を提供するクラス
import java.nio.file.Files;            // ファイルの読み書きや作成、削除などの操作を行うためのクラス
import java.nio.file.Path;             // ファイルやフォルダの場所（パス）を表現するためのクラス

/**
 *[クラスの役割]
 * - 解析されたテキスト情報を、指定された場所に物理的なファイル（.txt）として保存する「記録・出力担当」のクラスです。
 * - 文字化けを防ぐために UTF-8 形式を徹底し、出力先のフォルダが存在しない場合は
 * - 自動的に作成するなど、ユーザーの手間を省く親切な設計になっています。
 * [改善ポイント] 03-21
 * - 現代の Java (NIO.2) を使い、複雑な try-with-resources や OutputStream を
 * - 数行のシンプルなコードに置き換えました。
 */

public class TextFileWriter {

  /**
   * 指定されたテキストを指定のパスへ UTF-8 形式で書き込みます。
   *
   * @param text       保存したい文字列データ
   * @param outputPath 保存先となるファイルのパス
   */
  public void writeToFile(String text, String outputPath) {
     try{
       Path path = Path.of(outputPath); // 文字列のパスを、現代的な Path オブジェクトに変換
       Files.createDirectories(path.getParent()); //親フォルダが存在しなければ作成（存在していれば何もしない）
       Files.writeString(path, text, StandardCharsets.UTF_8); // 文字列を UTF-8 で一気にファイルへ書き込む（内部で自動的に close されます）
     }catch (IOException e){
       throw new RuntimeException("テキストファイルの保存に失敗しました: " + outputPath, e);
     }
  }
}