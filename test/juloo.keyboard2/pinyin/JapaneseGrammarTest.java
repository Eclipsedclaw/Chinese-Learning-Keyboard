package juloo.keyboard2.pinyin;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.Test;
import static org.junit.Assert.*;

public class JapaneseGrammarTest
{
  static final String[] WORDS = {
    "拉面\t\tラーメン\tn", "寿司\t\tすし\tn", "咖啡\t\tコーヒー\tn",
    "苹果\t\tりんご\tn", "手机\t携帯\tけいたい\tn", "钱\tお金\tおかね\tn",
    "门\t\tドア\tn", "衣服\t服\tふく\tn", "钥匙\t鍵\tかぎ\tn",
    "时间\t時間\tじかん\tn", "猫\t猫\tねこ\tn", "朋友\t友達\tともだち\tn",
    "老板\t社長\tしゃちょう\tn", "天气\t天気\tてんき\tn", "桌子\t机\tつくえ\tn",
    "日语\t日本語\tにほんご\tn", "电影\t映画\tえいが\tn", "书\t本\tほん\tn",
    "图书馆\t=図書館\tとしょかん\tl", "学校\t=学校\tがっこう\tl",
    "日本\t=日本\tにほん\tl", "店\t店\tみせ\tl", "银行\t=銀行\tぎんこう\tl",
    "去\t行く\tいく\t5", "妈妈\tお母さん\tおかあさん\tn",
    "吃\t食べる\tたべる\t1", "喝\t飲む\tのむ\t5", "睡\t寝る\tねる\t1",
    "买\t買う\tかう\t5", "睡觉\t寝る\tねる\t1", "起床\t起きる\tおきる\t1",
    "吃饭\tご飯を食べる\tごはんをたべる\t1", "喝酒\tお酒を飲む\tおさけをのむ\t5",
    "下雨\t雨が降る\tあめがふる\t5", "打电话\t電話する\tでんわする\ts",
    "迟到\t遅刻する\tちこくする\ts", "加班\t残業する\tざんぎょうする\ts",
    "结婚\t結婚する\tけっこんする\ts", "学习\t勉強する\tべんきょうする\ts",
    "感冒\t風邪を引く\tかぜをひく\t5", "抽烟\tタバコを吸う\tタバコをすう\t5",
    "贵\t高い\tたかい\ti", "便宜\t安い\tやすい\ti", "冷\t寒い\tさむい\ti",
    "好吃\t\tおいしい\ti", "可爱\t\tかわいい\ti", "方便\t便利\tべんり\ta",
    "安静\t静か\tしずか\ta", "漂亮\t\tきれい\ta", "好\t\tいい\ti",
    "谢谢\t\tありがとうございます\tp", "没问题\t大丈夫です\tだいじょうぶです\tp",
    "好的\t分かりました\tわかりました\tp", "晚安\t\tおやすみなさい\tp",
    "告诉我\t教えてください\tおしえてください\tp",
    "对牛弹琴\t\t", "先生\t\t", "要求\t\t",
    "狗\t犬\tいぬ\tn", "累\t疲れている\tつかれている\t1", "危险\t危険\tきけん\ta",
    "酒店\t\tホテル\tl", "阶段\t段階\tだんかい\tn", "工作\t仕事をする\tしごとをする\ts",
    "接受\t受け入れる\tうけいれる\t1", "名字\t名前\tなまえ\tn", "后悔\t後悔する\tこうかいする\ts",
    "吃东西\t何か食べる\tなにかたべる\t1", "等\t待つ\tまつ\t5",
  };

  final JapaneseGrammar g =
    new JapaneseGrammar(JapaneseDictionaryTest.make(WORDS.clone()));

  void check(String line, String writing)
  {
    JapaneseGrammar.Text t = g.translate(line);
    assertEquals(line, writing, (t == null) ? null : t.writing);
  }

  void check(String line, String writing, String reading)
  {
    check(line, writing);
    assertEquals(line, reading, g.translate(line).reading);
  }

  void check_not_understood(String... lines)
  {
    for (String l : lines)
      check(l, null);
  }

  /** [word] is the writing and the reading. [expected] is the same for each of
      the [forms], which are explained in [JapaneseRules.VERBS]. */
  static void check_forms(char kind, String word, String forms,
      String expected)
  {
    String[] w = word.split(" ");
    JapaneseGrammar.Text t = new JapaneseGrammar.Text(w[0], w[1], kind, false);
    StringBuilder b = new StringBuilder();
    for (char form : forms.toCharArray())
    {
      JapaneseGrammar.Text r = JapaneseGrammar.conjugate(t, form);
      b.append(b.length() == 0 ? "" : " ").append(r.writing).append(" ")
        .append(r.reading);
    }
    assertEquals(expected, b.toString());
  }

  @Test
  public void conjugated_verbs()
  {
    String f = "mntaclb";
    check_forms('5', "買う かう", f, "買い かい 買わ かわ 買って かって 買った かった 買え かえ 買わせ かわせ 買えば かえば");
    check_forms('5', "書く かく", f, "書き かき 書か かか 書いて かいて 書いた かいた 書け かけ 書かせ かかせ 書けば かけば");
    check_forms('5', "行く いく", f, "行き いき 行か いか 行って いって 行った いった 行け いけ 行かせ いかせ 行けば いけば");
    check_forms('5', "泳ぐ およぐ", f, "泳ぎ およぎ 泳が およが 泳いで およいで 泳いだ およいだ 泳げ およげ 泳がせ およがせ 泳げば およげば");
    check_forms('5', "話す はなす", f, "話し はなし 話さ はなさ 話して はなして 話した はなした 話せ はなせ 話させ はなさせ 話せば はなせば");
    check_forms('5', "待つ まつ", f, "待ち まち 待た また 待って まって 待った まった 待て まて 待たせ またせ 待てば まてば");
    check_forms('5', "死ぬ しぬ", f, "死に しに 死な しな 死んで しんで 死んだ しんだ 死ね しね 死なせ しなせ 死ねば しねば");
    check_forms('5', "遊ぶ あそぶ", f, "遊び あそび 遊ば あそば 遊んで あそんで 遊んだ あそんだ 遊べ あそべ 遊ばせ あそばせ 遊べば あそべば");
    check_forms('5', "読む よむ", f, "読み よみ 読ま よま 読んで よんで 読んだ よんだ 読め よめ 読ませ よませ 読めば よめば");
    check_forms('5', "帰る かえる", f, "帰り かえり 帰ら かえら 帰って かえって 帰った かえった 帰れ かえれ 帰らせ かえらせ 帰れば かえれば");
    check_forms('1', "食べる たべる", f, "食べ たべ 食べ たべ 食べて たべて 食べた たべた 食べられ たべられ 食べさせ たべさせ 食べれば たべれば");
    check_forms('s', "勉強する べんきょうする", f, "勉強し べんきょうし 勉強し べんきょうし 勉強して べんきょうして 勉強した べんきょうした 勉強でき べんきょうでき 勉強させ べんきょうさせ 勉強すれば べんきょうすれば");
    // The reading of 来 depends on the form
    check_forms('k', "来る くる", f, "来 き 来 こ 来て きて 来た きた 来られ こられ 来させ こさせ 来れば くれば");
    check_forms('k', "帰ってくる かえってくる", "mnt", "帰ってき かえってき 帰ってこ かえってこ 帰ってきて かえってきて");
    // ない
    check_forms('5', "時間がある じかんがある", "mn", "時間があり じかんがあり 時間が じかんが");
  }

  @Test
  public void conjugated_adjectives()
  {
    check_forms('i', "寒い さむい", "dnksr", "寒い さむい 寒くない さむくない 寒く さむく 寒 さむ 寒い さむい");
    check_forms('i', "いい いい", "dnks", "いい いい よくない よくない よく よく よ よ");
    check_forms('i', "かわいい かわいい", "nk", "かわいくない かわいくない かわいく かわいく");
    check_forms('a', "静か しずか", "dnksr", "静か しずか 静かじゃない しずかじゃない 静かに しずかに 静か しずか 静かな しずかな");
    // Only used when it is seen
    check_forms('i', "おいしい おいしい", "o", "おいしそう おいしそう");
    assertNull(JapaneseGrammar.conjugate(
          new JapaneseGrammar.Text("安い", "やすい", 'i', false), 'o'));
  }

  @Test
  public void verbs()
  {
    check("我想吃拉面", "ラーメンを食べたいです", "ラーメンをたべたいです");
    check("我不想喝咖啡", "コーヒーを飲みたくないです");
    check("我要买手机", "携帯を買います", "けいたいをかいます");
    check("我不喝酒", "お酒を飲みません");
    check("我会说日语", "日本語が話せます");
    check("不能抽烟", "タバコが吸えません");
    check("我在学习", "勉強しています");
    check("我已经吃饭了", "もうご飯を食べました");
    check("我还没吃饭", "まだご飯を食べていません");
    check("我没去过日本", "日本に行ったことがありません");
    check("我去过日本", "日本に行ったことがあります");
    check("必须去银行", "銀行に行かないといけません");
    check("不用打电话", "電話しなくてもいいです");
    check("喜欢看电影", "映画を見るのが好きです");
    check("我去学校", "学校に行きます");
    check("去买衣服", "服を買いに行きます");
    check("和朋友喝酒", "友達とお酒を飲みます");
    check("下雨了", "雨が降りました");
    check("我没结婚", "結婚していません");
    check("我吃饭呢", "ご飯を食べています");
    check("给他看手机", "彼に携帯を見せます");
  }

  /** How many, how long and how often. */
  @Test
  public void amounts()
  {
    check("两杯咖啡", "コーヒー二杯", "コーヒーにはい");
    check("我要一杯咖啡", "コーヒーを一杯ください", "コーヒーをいっぱいください");
    check("买了两本书", "本を二冊買いました", "ほんをにさつかいました");
    check("有三只猫", "猫が三匹います", "ねこがさんびきいます");
    check("他有两个朋友", "彼は友達が二人います", "かれはともだちがふたりいます");
    check("你买了几个苹果", "りんごをいくつ買いましたか");
    check("学习了两个小时", "二時間勉強しました", "にじかんべんきょうしました");
    check("去过三次日本", "日本に三回行ったことがあります", "にほんにさんかいいったことがあります");
    check("你去过几次日本", "日本に何回行ったことがありますか", "にほんになんかいいったことがありますか");
    check("学日语三年了", "日本語を勉強して三年になります");
    check("再睡一次", "もう一度寝てください");
    // Not counted
    check("买一个苹果", "りんごを買います");
    check("他是我的一个朋友", "彼は私の友達です");
    check("我一个人去学校", "一人で学校に行きます");
  }

  /** Living things and things are counted differently. */
  @Test
  public void counted_nouns()
  {
    check("三个阶段", "三つの段階", "みっつのだんかい");
    check("两个朋友", "二人の友達", "ふたりのともだち");
    check("一只猫", "一匹の猫", "いっぴきのねこ");
    check("这个工作", "この仕事", "このしごと");
    check("还有钱", "まだお金があります");
    check("还有苹果", "りんごもあります");
  }

  /** Nobody tells others what they do or feel as if it was a fact. */
  @Test
  public void statements_about_the_listener()
  {
    check("你喜欢猫", "猫が好きなんですね", "ねこがすきなんですね");
    check("你不喜欢猫", "猫は好きじゃないんですね");
    check("你想去日本", "日本に行きたいんですね");
    check("你昨天没来", "昨日は来なかったんですね", "きのうはこなかったんですね");
    check("你会说日语", "日本語が話せるんですね");
    check("你会后悔的", "後悔しますよ");
    check("你可以去了", "もう行ってもいいですよ");
    check("你很漂亮", "とてもきれいですね");
    check("你妈妈很漂亮", "あなたのお母さんはとてもきれいですね");
    // Not about the listener, requests and questions
    check("我喜欢猫", "猫が好きです");
    check("他很累", "彼はとても疲れています");
    check("你去哪里", "どこに行きますか");
    check("你先吃饭", "先にご飯を食べてください");
  }

  /** The form that is in dictionaries, found from the polite one. */
  @Test
  public void dictionary_forms()
  {
    String[] verbs = { "買う かう 5", "行く いく 5", "話す はなす 5", "待つ まつ 5", "死ぬ しぬ 5",
      "遊ぶ あそぶ 5", "飲む のむ 5", "帰る かえる 5", "泳ぐ およぐ 5", "起きる おきる 1", "食べる たべる 1", "見る みる 1",
      "勉強する べんきょうする s", "びっくりする びっくりする s", "来る くる k", "持ってくる もってくる k",
      "風邪をひく かぜをひく 5", "雨が降る あめがふる 5", "愛する あいする s", "なくす なくす 5" };
    for (String v : verbs)
    {
      String[] w = v.split(" ");
      JapaneseGrammar.Text t = new JapaneseGrammar.Text(w[0], w[1], w[2].charAt(0), false);
      t = JapaneseGrammar.dictionary_form(JapaneseGrammar.conjugate(t, 'm'));
      assertEquals(v, t.writing + " " + t.reading + " " + t.kind);
    }
  }

  /** Requests are not made after a subject like 我. */
  @Test
  public void requests()
  {
    check("别迟到", "遅刻しないでください");
    check("写abc", null); // Unknown word
    check("帮我买咖啡", "コーヒーを買ってもらえますか");
    check("快起床", "早く起きてください");
    check("一起吃饭吧", "一緒にご飯を食べましょう");
    check("把门关上", "ドアを閉めてください");
    check("说你的名字", "名前を言ってください");
    check("去银行等我", "銀行で待っていてください");
    check("你要喝酒吗", "お酒を飲みますか");
    check("我把钥匙丢了", "鍵をなくしました");
  }

  @Test
  public void questions()
  {
    check("你想吃什么", "何を食べたいですか", "なにをたべたいですか");
    check("你吃饭了吗", "もうご飯を食べましたか");
    check("你几点起床", "何時に起きますか", "なんじにおきますか");
    check("你什么时候去日本", "いつ日本に行きますか");
    check("为什么不吃饭", "どうしてご飯を食べないんですか");
    check("你去不去学校", "学校に行きますか");
    check("手机在哪里", "携帯はどこですか");
    check("这个多少钱", "これはいくらですか");
    check("有时间吗", "時間がありますか");
    check("要不要喝咖啡", "コーヒーを飲みませんか");
    check("我吃什么", "何を食べればいいですか");
    check("好冷吗", "寒いですか");
    check("昨天为什么不来", "昨日はどうして来なかったんですか");
    // What or something
    check("你想吃点什么", "何を食べたいですか", "なにをたべたいですか");
    check("今天喝点什么呢", "今日は何を飲みますか");
    check("你吃了些什么", "何を食べましたか");
    check("我想吃点什么", "何か食べたいです", "なにかたべたいです");
    check("你想吃点什么吗", "何か食べたいですか");
    check("给我买点什么", "何か買ってください");
  }

  @Test
  public void when_it_happens()
  {
    check("明天去吧", "明日行きましょう", "あしたいきましょう");
    check("我明天打电话", "明日電話します");
    check("他周末去", "彼は週末に行きます");
    check("昨天来了", "昨日来ました");
    check("周末来了", "週末が来ました");
    // With は when something else comes before the verb or for the whole day
    check("今晚吃拉面吧", "今晩はラーメンを食べましょう");
    check("今天学习吧", "今日は勉強しましょう");
    check("我明天不去", "明日は行きません");
    check("今晚别去", "今晩は行かないでください");
    // Starting at that time
    check("今天开始学习", "今日から勉強します", "きょうからべんきょうします");
    check("我从明天开始上班", "明日から仕事です");
    check("八点开始上课", "八時から授業です", "はちじからじゅぎょうです");
    check("最近开始学日语", "最近日本語を勉強し始めました");
    check("从现在开始不喝酒", "これからお酒を飲みません");
  }

  @Test
  public void subjects()
  {
    check("他在图书馆学习", "彼は図書館で勉強しています");
    check("我妈妈在睡觉", "母は寝ています", "はははねています");
    check("你妈妈在睡觉", "あなたのお母さんは寝ています");
    check("拉面很好吃", "ラーメンはとてもおいしいです");
    check("这家店很安静", "この店はとても静かです");
    check("我的手机在桌子上", "私の携帯は机の上にあります");
    check("谁吃了", "誰が食べましたか");
    check("老板让我加班", "社長に残業するように言われました");
    check("拉面比寿司好吃", "ラーメンはすしよりおいしいです");
    check("他妈妈很漂亮", "彼のお母さんはとてもきれいです");
    check("这是酒店", "ここはホテルです");
    check("你朋友跑了", "あなたの友達が逃げました");
    check("他需要时间", "彼には時間が必要です");
    check("谢谢你让我去", "行かせてくれてありがとうございます");
    check("有人来过", "誰かが来ました");
    check("他是我朋友", "彼は私の友達です");
    check("我的手机呢", "私の携帯は？");
    check("你就是这样", "あなたはそういう人です");
    check("书很多", "本が多いです");
  }

  @Test
  public void adjectives()
  {
    check("太贵了", "高すぎます");
    check("不贵", "高くないです");
    check("有点冷", "ちょっと寒いです");
    check("越来越冷了", "だんだん寒くなってきました");
    check("便宜多了", "ずっと安いです");
    check("这个方便吗", "これは便利ですか");
    check("我觉得很漂亮", "とてもきれいだと思います");
    check("看起来很好吃", "おいしそうです");
  }

  @Test
  public void nouns()
  {
    check("我的手机", "私の携帯", "わたしのけいたい");
    check("好吃的拉面", "おいしいラーメン");
    check("昨天买的衣服", "昨日買った服", "きのうかったふく");
    check("我想买的书", "私が買いたい本");
    check("桌子上有猫", "机の上に猫がいます");
    check("没有钱", "お金がありません");
    check("我不喜欢猫", "猫は好きじゃないです");
    check("我没吃东西", "何も食べませんでした", "なにもたべませんでした");
    check("我想吃东西", "何か食べたいです");
    check("接受现实", null); // Unknown word
    check("我不能接受", "受け入れられません");
  }

  @Test
  public void times()
  {
    check("明天去学校", "明日は学校に行きます", "あしたはがっこうにいきます");
    check("昨天很冷", "昨日はとても寒かったです");
    check("昨天没下雨", "昨日は雨が降りませんでした");
    check("周末天气怎么样", "週末の天気はどうですか");
    check("明天下午三点去银行", "明日の午後三時に銀行に行きます", "あしたのごごさんじにぎんこうにいきます");
    check("我每天学习日语", "毎日日本語を勉強します");
  }

  @Test
  public void clock_and_dates()
  {
    check("八点见", "八時に会いましょう");
    check("明天八点", "明日の八時");
    check("明天下午三点", "明日の午後三時");
    check("明天上午九点", "明日の午前九時", "あしたのごぜんくじ");
    check("现在八点了", "今は八時です");
    check("八点了", "もう八時です");
    check("我八点二十去学校", "八時二十分に学校に行きます");
    check("从八点到九点", "八時から九時まで");
    check("三点的电影", "三時の映画");
    check("五月一号去日本", "五月一日に日本に行きます", "ごがつついたちににほんにいきます");
    check("我三天后去日本", "三日後に日本に行きます");
    // May be a size or a room, not a day
    check("三号", null);
  }

  /** What is said with a number only. */
  @Test
  public void ages_prices_durations()
  {
    check("我二十岁", "二十歳です", "はたちです");
    check("他三岁了", "彼は三歳になりました");
    check("你二十岁吗", "二十歳ですか");
    check("一共三十块", "全部で三十元です");
    check("这个三十块", "これは三十元です");
    check("还有五分钟", "あと五分です");
    check("十分钟到", "十分で着きます");
    check("一天三次", "一日に三回");
    check("我两天没睡", "二日間寝ていません");
    check("二十五本书", "二十五冊の本", "にじゅうごさつのほん");
  }

  @Test
  public void giving()
  {
    check("把钥匙给我", "鍵を渡してください");
    check("钥匙给我", "鍵を渡してください");
    check("钥匙给你", "鍵をどうぞ");
    check("钥匙给他了", "彼に鍵を渡しました");
    check("把钱还给他", "彼にお金を返してください");
    check("我把钱还给他了", "彼にお金を返しました");
    check("别把钱给他", "彼にお金を渡さないでください");
    check("我想把钱给他", "彼にお金を渡したいです");
    check("借他钱", "彼にお金を貸します");
    check("借钱给我", "お金を貸してください");
    check("打电话给妈妈", "母に電話します");
    check("给我打个电话", "電話してください");
    // Who gives decides between くれる and あげる
    check("他给我钱了", "彼はお金をくれました");
    check("他给了我一本书", "彼は本をくれました");
    check("我给了他一本书", "彼に本をあげました");
    check("送妈妈一本书", "母に本をあげます");
    check("这是给妈妈的", "これは母にあげるものです");
    check("给我五分钟", "五分ください");
    check("再给我五分钟", "あと五分ください");
  }

  @Test
  public void thanks()
  {
    check("谢谢你告诉我", "教えてくれてありがとうございます", "おしえてくれてありがとうございます");
    check("谢谢你等我", "待ってくれてありがとうございます");
  }

  /** What others want and feel. */
  @Test
  public void other_people()
  {
    check("我想去日本", "日本に行きたいです");
    check("他想去日本", "彼は日本に行きたがっています");
    check("他在吗", "彼はいますか");
    check("手机还在吗", "携帯はまだありますか");
    check("每个人都去学校", "みんな学校に行きます");
    String[] lines = {
      "すごく怖いです すごくこわいです", "好怕", "すごく怖がっています すごくこわがっています",
      "とても怖いです とてもこわいです", "很可怕", "とても怖いです とてもこわいです",
      "とてもつらいです とてもつらいです", "很痛苦", "とても苦しんでいます とてもくるしんでいます",
      "犬が怖いです いぬがこわいです", "怕狗", "犬を怖がっています いぬをこわがっています",
    };
    for (int i = 0; i < lines.length; i += 3)
    {
      String[] r = lines[i].split(" ");
      JapaneseGrammar.Text t = JapaneseGrammar.felt_by_others(
          new JapaneseGrammar.Text(r[0], r[1], 'p', false), lines[i + 1]);
      assertEquals(lines[i + 2], t.writing + " " + t.reading);
    }
  }

  /** Lines of the dictionary after a person or several persons. */
  @Test
  public void about_persons()
  {
    String[] lines = {
      "ここです", "他", "在这里", "ここにいます", "そこにありますよ", "他", "就在那", "そこにいますよ",
      "すぐ近くです", "他", "就在附近", "すぐ近くにいます",
      "どれも同じです", "他们", "都一样", "みんな同じです", "どれも同じです", "他", "都一样", "どれも同じです",
      "全部あります", "我们", "都有", "みんな持っています", "全部聞こえました", "大家", "都听到了", "みんな聞こえました",
      "全部聞こえました", "我", "都听到了", "全部聞こえました", "大丈夫です", "他们", "都没事", "大丈夫です",
    };
    for (int i = 0; i < lines.length; i += 4)
      assertEquals(lines[i + 1] + lines[i + 2], lines[i + 3], JapaneseGrammar.about_persons(
            new JapaneseGrammar.Text(lines[i], lines[i], 'p', false), lines[i + 1],
            lines[i + 2]).writing);
  }

  /** できる and 来る, nouns that end with い. */
  @Test
  public void explained()
  {
    String[] lines = {
      "もちろんできます", "もちろんできるんです", "飛んできます", "飛んでくるんです", "行きます", "行くんです",
      "私のせいです", "私のせいなんです", "嫌いです", "嫌いなんです", "高いです", "高いんです", "見てみたいです", "見てみたいんです",
      "分かりません", "分からないんです", "来ませんでした", "来なかったんです", "学生です", "学生なんです",
    };
    for (int i = 0; i < lines.length; i += 2)
      assertEquals(lines[i], lines[i + 1], JapaneseGrammar.explain(
            new JapaneseGrammar.Text(lines[i], lines[i], 'v', false)).writing);
  }

  @Test
  public void several_clauses()
  {
    check("睡觉前看书", "寝る前に本を読みます");
    check("吃完饭去图书馆", "ご飯を食べたら図書館に行きます");
    check("下雨的时候不去", "雨が降る時、行きません");
    check("如果下雨就不去了", "雨が降ったらもう行きません");
    check("到学校告诉我", "学校に着いたら教えてください");
  }

  /** The words of the real list must not disturb the rules. */
  @Test
  public void with_the_real_list()
  {
    JapaneseGrammar grammar = new JapaneseGrammar(
        new JapaneseDictionary(JapaneseDictionaryTest.data()));
    String[] lines = {
      "我一个人去", "一人で行きます", "我有一个梦想", "夢があります",
      "我们在一起", "一緒にいます", "我想过了", "もう考えました",
      "现在就行", "今でいいです", "但快了", "でも、もうすぐです",
      "他很讨厌", "彼はとても嫌です", "这个国家很漂亮", "この国はとてもきれいです",
      "从这里看", "ここから見ます", "我不想杀人", "人を殺したくないです",
      "他是我的一个朋友", "彼は私の友達です", "你有一条新留言", "新しいメッセージがあります",
      "今天想吃拉面", "今日はラーメンを食べたいです", "你周末有时间吗", "週末空いていますか",
      "那警察呢", "じゃあ、警察は？", "坐这吧", "ここに座りましょう",
      "自己看吧", "自分で見てください", "要多吃水果", "たくさん果物を食べてくださいね",
      "主要原因", "主な原因", "他怎么了", "彼はどうしたんですか",
      "房间很大", "部屋は広いです", "她很痛苦", "彼女はとても苦しんでいます",
      "他就在那儿", "彼はそこにいますよ", "他们都一样", "彼らはみんな同じです", "这里什么都没有", "ここには何もありません",
      "那就是你的错", "それはあなたのせいです", "为什么是我的错", "どうして私のせいなんですか",
      "谢谢你通知我", "知らせてくれてありがとうございます", "你当然能", "もちろんできますよ",
      "王老师请问您在吗", "王先生、すみません、今いいですか",
      "给妈妈买东西", "母に何か買います", "我现在好多了", "今はだいぶ良くなりました",
      "我告诉妈妈了", "母に言いました", "社会在变化", "社会は変わりつつあります",
      "一直想去日本", "ずっと日本に行きたかったんです", "宝贝我爱你", "愛しています",
    };
    for (int i = 0; i < lines.length; i += 2)
      assertEquals(lines[i], lines[i + 1], grammar.translate(lines[i]).writing);
    // 应该吧 is what the speaker thinks
    assertNull(grammar.translate("他应该吧"));
  }

  /** Lines of the dictionary can follow a subject or an adverb. */
  @Test
  public void complete_lines()
  {
    check("明天没问题", "明日は大丈夫です");
    check("好的没问题", "分かりました、大丈夫です");
    check("那晚安", "じゃあ、おやすみなさい");
    // They are not said about something
    check_not_understood("苹果好的", "苹果谢谢", "他晚安");
    check("好冷好冷", "寒いですね");
  }

  /** It's better to show nothing than something wrong. */
  @Test
  public void not_understood()
  {
    check_not_understood("", "我", "我我", "的", "我拉面", "吃吃吃",
        "我想", "想我吃", "对牛弹琴", "我对牛弹琴", "先生好", "要求钱", "abc",
        "我想吃abc", "我想吃𠮷", "你想吃什么吗", "拉面吃我", "我不知道什么",
        // These look like a subject and a verb or an adjective
        "猫来", "那来", "银行好", "手机学习", "书去");
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < 50; i++)
      b.append("我想吃拉面");
    check_not_understood(b.toString());
  }

  /** The result is always complete and the reading has no kanji. */
  static void check_text(String line, JapaneseGrammar.Text t)
  {
    if (t == null)
      return;
    assertTrue(line, t.writing.length() > 0 && t.reading.length() > 0);
    assertFalse(line + " " + t.reading,
        t.reading.matches(".*[\\u4e00-\\u9fff\\[\\]{}|_!?].*"));
    assertFalse(line + " " + t.writing, t.writing.matches(".*[\\[\\]{}|_!?].*"));
  }

  /** Nothing that is typed stops the keyboard. */
  @Test
  public void any_text()
  {
    List<String> pieces = new ArrayList<String>();
    for (String w : WORDS)
      pieces.add(w.substring(0, w.indexOf('\t')));
    String[][] tables = { JapaneseRules.VERBS, JapaneseRules.ADJECTIVES,
      JapaneseRules.NOUNS, JapaneseRules.SUBJECTS, JapaneseRules.TIMES,
      JapaneseRules.ADVERBS, JapaneseRules.QUESTIONS,
      JapaneseRules.OBJECT_VERBS };
    for (String[] table : tables)
      for (int i = 0; i < table.length; i += 2)
        for (String zh : table[i].split("[|]"))
          for (String piece : zh.split("[_!?]"))
            if (piece.length() > 0)
              pieces.add(piece);
    for (char c : "我你他的了吗不没在有是去来把比给过着得很太都也这那什么一两几个本杯次天年".toCharArray())
      pieces.add(String.valueOf(c));
    Random random = new Random(1);
    int translated = 0;
    for (int i = 0; i < 20000; i++)
    {
      StringBuilder b = new StringBuilder();
      for (int n = 1 + random.nextInt(5); n > 0; n--)
        b.append(pieces.get(random.nextInt(pieces.size())));
      String line = b.toString();
      JapaneseGrammar.Text t = g.translate(line);
      check_text(line, t);
      translated += (t == null) ? 0 : 1;
    }
    assertTrue("" + translated, translated > 200);
  }

  /** The words of the app can be used in every rule. */
  @Test
  public void every_word()
  {
    JapaneseGrammar grammar = new JapaneseGrammar(
        new JapaneseDictionary(JapaneseDictionaryTest.data()));
    String text = new String(JapaneseDictionaryTest.data(),
        Charset.forName("UTF-8"));
    for (String l : text.split("\n"))
    {
      String word = l.substring(0, l.indexOf('\t'));
      for (String line : new String[]{ "我想" + word, word + "很" + word })
        check_text(line, grammar.translate(line));
    }
  }
}
