INSERT INTO users (name) VALUES
('田中 太郎'),
('佐藤 花子'),
('鈴木 一郎');

INSERT INTO projects (name, client_name) VALUES
('勤怠管理システム', 'ABC株式会社'),
('ECサイト刷新', 'DEF商事'),
('社内ポータル改修', '社内案件');

-- 適当に直近10日分くらい
INSERT INTO work_logs (work_date, hours, category, note, user_id, project_id) VALUES
-- 田中 x 勤怠
(current_date - 9, 6.0, '設計', '要件確認', 1, 1),
(current_date - 8, 7.5, '実装', '画面周り', 1, 1),
(current_date - 7, 7.0, '実装', 'API実装', 1, 1),
(current_date - 6, 6.5, 'テスト', '結合テスト', 1, 1),

-- 佐藤 x EC
(current_date - 9, 5.0, '設計', '商品検索要件', 2, 2),
(current_date - 8, 7.0, '実装', '検索API', 2, 2),
(current_date - 7, 7.5, '実装', 'カート機能', 2, 2),
(current_date - 6, 6.0, 'テスト', 'E2Eテスト', 2, 2),

-- 鈴木 x ポータル
(current_date - 5, 6.0, '実装', '通知機能', 3, 3),
(current_date - 4, 7.0, '実装', 'ダッシュボード', 3, 3),
(current_date - 3, 6.5, 'テスト', '画面テスト', 3, 3),
(current_date - 2, 5.5, '運用', 'お問い合わせ対応', 3, 3);
