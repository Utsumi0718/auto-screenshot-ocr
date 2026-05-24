package com.example.util;

import java.io.File; // ファイルやディレクトリの操作を行うための標準クラス

/**
 [クラスの役割]
 * - スクリーンショット撮影時などに作成された「一時的な作業用ファイルやディレクトリ」を
 * - 削除・清掃するためのユーティリティクラスです。
 * - 処理完了後に不要なデータをディスクから消去し、PC環境をクリーンな状態に保つ「清掃員」の役割を果たします。
 */

public class TempFileManager {

  /**
   * 指定されたディレクトリ内のすべてのファイルと、そのディレクトリ自体を削除します。
   * @param dirPath 削除対象となるディレクトリのパス
   */
  public static void cleanup(String dirPath) {

    // パス文字列から、Javaでファイル操作を行うための File オブジェクトを作成
    File dir = new File(dirPath);

    // そもそも対象のフォルダが存在しない場合は、掃除の必要がないので即座に終了する
    if (!dir.exists()) return;

    // ディレクトリ内にあるファイルや子フォルダの一覧を取得する
    // ※ listFiles() は I/O エラーやアクセス権限不足で null を返す可能性があるためチェックが必須
    File[] files = dir.listFiles();

    // 一覧の取得に失敗した（nullだった）場合、警告を出して処理を中断する
    if (files == null) {
      System.err.println("警告: ディレクトリの内容を取得できませんでした: " + dirPath);
      return;
    }

    // 取得したファイル一覧を一つずつ取り出してループ処理を行う
    for (File file : files) {
      // ファイルを物理的に削除する
      // delete() は「成功したらtrue、失敗したらfalse」を返すため、!（否定）で失敗時を判定
      if (!file.delete()) {
        // 削除に失敗した場合（他のソフトが開いている時など）は、警告ログを出して知らせる
        System.err.println("警告: 一時ファイルの削除に失敗しました: " + file.getAbsolutePath());
      }
    }

    // 中身が空になったはずなので、最後にディレクトリ（親フォルダ）自体を削除する
    if (!dir.delete()) {
      // ディレクトリの削除に失敗した場合は警告を出す
      System.err.println("警告: 一時ディレクトリの削除に失敗しました: " + dir.getAbsolutePath());
    }
  }
}
