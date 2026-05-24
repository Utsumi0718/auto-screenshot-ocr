package com.example.ocr;

import java.io.File;      // ファイルやフォルダのパス（場所）を扱うためのクラス
import java.util.Arrays;   // 配列の並べ替えや検索などの操作を行うためのユーティリティクラス
import java.util.List;      // リスト構造を扱うための「共通のルール（インターフェース）」


/**
 *[クラスの役割]
 * - 指定されたフォルダ(一時フォルダ)の中から、解析対象となる画像ファイル（.png, .jpg）だけを
 * - 探し出してリスト化する「仕分け担当」のクラスです。
 * - フォルダ内に画像以外の不要なファイルが混じっていても、OCR処理に必要なものだけを
 * - 確実に抽出して後続のプロセスへ引き渡す役割を担います。
 * 03-21[改善ポイント]
 *  - OSに依存せず、確実にファイル名順（ページ順）で処理できるようにソート処理を追加しました。
 */

public class ImageFileFinder {

  public List<File> findImages(String directoryPath) {

    // 指定パスを File オブジェクトに変換
    File dir = new File(directoryPath);

    // 存在チェックとディレクトリチェック
    if (!dir.exists() || !dir.isDirectory()) {
      throw new IllegalArgumentException(
          "指定されたパスは存在しないかディレクトリではありません: " + directoryPath
      );
    }

    //拡張子が png または jpg のものだけをフィルタリングして取得
    File[] files = dir.listFiles((d,name) ->{
      String lower = name.toLowerCase();
      return lower.endsWith(".png") || lower.endsWith(".jpg");
    });

    // ディレクトリ内のファイル一覧を取得（null の可能性あり）
    if (files == null) {
      throw new IllegalStateException("ディレクトリの内容を取得できません: " + directoryPath);
    }

    // 【重要】ページ順がバラバラになるのを防ぐため、ファイル名で確実にソートする
    Arrays.sort(files);

    return Arrays.asList(files);
  }
}
