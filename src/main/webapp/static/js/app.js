/**
 * Java Claude Agent - Web Interface JavaScript
 */

(function() {
    'use strict';
    
    let path = window.location.pathname;
    if (path && !path.endsWith('/')) {
        path = path + '/';
    }
    const API_BASE = (path || '/') + 'api';
    
    let sessionId = null;
    let isLoading = false;
    let currentLang = localStorage.getItem('lang') || 'zh';
    let currentTheme = localStorage.getItem('theme') || 'light';
    let currentModelId = null;
    
    // Translations
    const i18n = {
        zh: {
            loading: '思考中...',
            send: '发送',
            refreshThinking: '刷新',
            thinkingLogsTitle: '思考日志',
            configUnavailable: '配置不可用',
            unknownError: '未知错误',
            connectionFailed: '连接失败: ',
            welcomeTitle: '欢迎！我是 Claude Code 风格的 AI 编程助手。',
            welcomeDesc: '您可以让我帮助您完成编码任务、文件操作等。',
            placeholder: '输入您的消息...',
            configLabel: '模型: ',
            savingConfig: '保存中...',
            configSaved: '配置已保存',
            configFailed: '保存失败',
            switchingModel: '切换中...',
            modelSwitched: '模型已切换',
            deleting: '删除中...',
            modelDeleted: '配置已删除',
            loadingLogs: '加载日志中...',
            loadingModels: '加载模型列表...',
            noModels: '暂无已保存的模型配置',
            use: '使用',
            delete: '删除',
            confirmDelete: '确定要删除这个模型配置吗?',
            // Tab titles
            tabChat: '对话',
            tabFiles: '文件',
            tabSettings: '模型',
            tabLogs: '日志',
            tabTokens: '费用',
            tabSkills: '技能',
            // Settings
            addNewModel: '添加新模型配置',
            addNewModelButton: '新增模型',
            editModelTitle: '修改模型配置',
            configName: '配置名称',
            configNamePlaceholder: '例如: claude-sonnet',
            modelId: 'Model ID',
            modelIdPlaceholder: '例如: claude-sonnet-4-20250514',
            apiKey: 'API Key',
            apiKeyPlaceholder: 'sk-xxx',
            apiUrl: 'API 地址 (可选)',
            apiUrlPlaceholder: 'https://api.anthropic.com',
            proxyHost: '代理主机 (可选)',
            proxyHostPlaceholder: '127.0.0.1',
            proxyPort: '代理端口 (可选)',
            proxyPortPlaceholder: '10809',
            testConfig: '测试模型',
            saveConfig: '保存配置',
            savedModels: '已保存的模型配置',
            // Tokens
            inputTokens: '输入Token',
            outputTokens: '输出Token',
            totalTokens: '总Token',
            estCost: '预估费用',
            tokenDetails: 'Token 详情',
            loadingTokens: '加载中...',
            commandOnly: '仅显示命令',
            collapseOutput: '输出默认折叠',
            expand: '展开',
            collapse: '折叠',
            commandLabel: '命令',
            recentChats: '最近对话',
            newChat: '新建',
            emptyChats: '暂无会话',
            chatMenu: '对话',
            deleteChat: '删除对话',
            confirmDeleteChat: '确定要删除当前对话吗?',
            uploadFile: '上传文件',
            uploadShort: '上传',
            uploading: '上传中...',
            fileTooLarge: '文件超过500MB，无法上传',
            pasteImageLimit: '一次最多粘贴3张图片，已自动忽略多余图片',
            chatFileLimit: '最多选择 3 个文件',
            download: '下载',
            filesTitle: '文件管理',
            chatFileNone: '不使用文件',
            filesSearchPlaceholder: '搜索文件',
            filesFilterAll: '全部',
            filesFilterUpload: '上传',
            filesFilterOutput: '输出',
            skillsTitle: '自定义技能',
            skillName: '技能名称',
            skillNamePlaceholder: '例如: write_summary',
            skillCategory: '分类',
            skillCategoryPlaceholder: '例如: 资讯简报',
            skillCategoryDefault: '未分类',
            skillCategoryFilter: '分类筛选',
            skillCategoryAll: '全部分类',
            skillDesc: '描述',
            skillDescPlaceholder: '描述技能用途',
            skillTemplate: '模板',
            skillTemplatePlaceholder: '例如: 请根据以下内容生成总结: {{input}}',
            saveSkill: '保存技能',
            savedSkills: '已注册技能',
            editSkill: '编辑技能',
            skillTestTitle: '技能测试',
            skillTestSelect: '选择技能',
            skillFileSelect: '选择文件',
            skillFileNone: '不使用文件',
            skillTestInput: '输入内容',
            skillTestPlaceholder: '输入测试内容',
            runSkill: '运行技能',
            skillTestOutputEmpty: '暂无输出',
            skillNotFound: '未找到技能',
            skillOutputDownload: '下载结果',
            skillUsed: '已使用技能: ',
            skillEnable: '启用',
            skillDisable: '停用'
        },
        en: {
            loading: 'Thinking...',
            send: 'Send',
            refreshThinking: 'Refresh',
            thinkingLogsTitle: 'Thinking Logs',
            configUnavailable: 'Config unavailable',
            unknownError: 'Unknown error',
            connectionFailed: 'Connection failed: ',
            welcomeTitle: 'Welcome! I\'m a Claude Code-like AI coding agent.',
            welcomeDesc: 'You can ask me to help with coding tasks, file operations, and more.',
            placeholder: 'Type your message...',
            configLabel: 'Model: ',
            savingConfig: 'Saving...',
            configSaved: 'Config saved',
            configFailed: 'Failed to save',
            switchingModel: 'Switching...',
            modelSwitched: 'Model switched',
            deleting: 'Deleting...',
            modelDeleted: 'Config deleted',
            loadingLogs: 'Loading logs...',
            loadingModels: 'Loading models...',
            noModels: 'No saved model configs',
            use: 'Use',
            delete: 'Delete',
            confirmDelete: 'Are you sure you want to delete this model config?',
            // Tab titles
            tabChat: 'Chat',
            tabFiles: 'Files',
            tabSettings: 'Model',
            tabLogs: 'Logs',
            tabTokens: 'Cost',
            tabSkills: 'Skills',
            // Settings
            addNewModel: 'Add New Model Config',
            addNewModelButton: 'Add Model',
            editModelTitle: 'Edit Model Config',
            configName: 'Config Name',
            configNamePlaceholder: 'e.g., claude-sonnet',
            modelId: 'Model ID',
            modelIdPlaceholder: 'e.g., claude-sonnet-4-20250514',
            apiKey: 'API Key',
            apiKeyPlaceholder: 'sk-xxx',
            apiUrl: 'API URL (Optional)',
            apiUrlPlaceholder: 'https://api.anthropic.com',
            proxyHost: 'Proxy Host (Optional)',
            proxyHostPlaceholder: '127.0.0.1',
            proxyPort: 'Proxy Port (Optional)',
            proxyPortPlaceholder: '10809',
            testConfig: 'Test Model',
            saveConfig: 'Save Config',
            savedModels: 'Saved Model Configs',
            // Tokens
            inputTokens: 'Input Tokens',
            outputTokens: 'Output Tokens',
            totalTokens: 'Total Tokens',
            estCost: 'Est. Cost',
            tokenDetails: 'Token Details',
            loadingTokens: 'Loading...',
            commandOnly: 'Show commands only',
            collapseOutput: 'Collapse output by default',
            expand: 'Expand',
            collapse: 'Collapse',
            commandLabel: 'Command',
            recentChats: 'Recent chats',
            newChat: 'New',
            emptyChats: 'No chats',
            chatMenu: 'Chat',
            deleteChat: 'Delete chat',
            confirmDeleteChat: 'Delete current chat?',
            uploadFile: 'Upload File',
            uploadShort: 'Upload',
            uploading: 'Uploading...',
            fileTooLarge: 'File exceeds 500MB limit',
            pasteImageLimit: 'You can paste up to 3 images at a time. Extra images were ignored.',
            chatFileLimit: 'Select up to 3 files',
            download: 'Download',
            filesTitle: 'File Manager',
            chatFileNone: 'No file',
            filesSearchPlaceholder: 'Search files',
            filesFilterAll: 'All',
            filesFilterUpload: 'Upload',
            filesFilterOutput: 'Output',
            skillsTitle: 'Custom Skills',
            skillName: 'Skill Name',
            skillNamePlaceholder: 'e.g., write_summary',
            skillCategory: 'Category',
            skillCategoryPlaceholder: 'e.g., Briefing',
            skillCategoryDefault: 'Uncategorized',
            skillCategoryFilter: 'Category Filter',
            skillCategoryAll: 'All Categories',
            skillDesc: 'Description',
            skillDescPlaceholder: 'Describe what the skill does',
            skillTemplate: 'Template',
            skillTemplatePlaceholder: 'e.g., Summarize the following content: {{input}}',
            saveSkill: 'Save Skill',
            savedSkills: 'Registered Skills',
            editSkill: 'Edit Skill',
            skillTestTitle: 'Skill Test',
            skillTestSelect: 'Select Skill',
            skillFileSelect: 'Select File',
            skillFileNone: 'No file',
            skillTestInput: 'Input',
            skillTestPlaceholder: 'Enter test content',
            runSkill: 'Run Skill',
            skillTestOutputEmpty: 'No output yet',
            skillNotFound: 'Skill not found',
            skillOutputDownload: 'Download output',
            skillUsed: 'Skill used: ',
            skillEnable: 'Enable',
            skillDisable: 'Disable'
        },
        ja: {
            loading: '考え中...',
            send: '送信',
            refreshThinking: '更新',
            thinkingLogsTitle: '思考ログ',
            configUnavailable: '設定不可',
            unknownError: '不明なエラー',
            connectionFailed: '接続失敗: ',
            welcomeTitle: 'ようこそ。Claude Code風のAIコーディングエージェントです。',
            welcomeDesc: 'コーディングやファイル操作などをお手伝いします。',
            placeholder: 'メッセージを入力...',
            configLabel: 'モデル: ',
            savingConfig: '保存中...',
            configSaved: '保存完了',
            configFailed: '保存失敗',
            switchingModel: '切替中...',
            modelSwitched: '切替完了',
            deleting: '削除中...',
            modelDeleted: '削除完了',
            loadingLogs: 'ログ読込中...',
            loadingModels: 'モデル一覧読込中...',
            noModels: '保存済みモデルなし',
            use: '使用',
            delete: '削除',
            confirmDelete: 'このモデルを削除しますか？',
            tabChat: 'チャット',
            tabFiles: 'ファイル',
            tabSettings: 'モデル',
            tabLogs: 'ログ',
            tabTokens: '費用',
            tabSkills: 'スキル',
            addNewModel: '新規モデル設定',
            addNewModelButton: 'モデル追加',
            editModelTitle: 'モデル設定を編集',
            configName: '設定名',
            configNamePlaceholder: '例: claude-sonnet',
            modelId: 'Model ID',
            modelIdPlaceholder: '例: claude-sonnet-4-20250514',
            apiKey: 'API Key',
            apiKeyPlaceholder: 'sk-xxx',
            apiUrl: 'API URL (任意)',
            apiUrlPlaceholder: 'https://api.anthropic.com',
            proxyHost: 'プロキシホスト (任意)',
            proxyHostPlaceholder: '127.0.0.1',
            proxyPort: 'プロキシポート (任意)',
            proxyPortPlaceholder: '10809',
            testConfig: 'モデルテスト',
            saveConfig: '保存',
            savedModels: '保存済みモデル',
            inputTokens: '入力トークン',
            outputTokens: '出力トークン',
            totalTokens: '総トークン',
            estCost: '推定費用',
            tokenDetails: 'トークン詳細',
            loadingTokens: '読み込み中...',
            commandOnly: 'コマンドのみ表示',
            collapseOutput: '出力を既定で折りたたむ',
            expand: '展開',
            collapse: '折りたたむ',
            commandLabel: 'コマンド',
            recentChats: '最近の会話',
            newChat: '新規',
            emptyChats: '会話なし',
            chatMenu: 'チャット',
            deleteChat: 'チャットを削除',
            confirmDeleteChat: '現在のチャットを削除しますか？',
            uploadFile: 'ファイルをアップロード',
            uploadShort: 'アップロード',
            uploading: 'アップロード中...',
            fileTooLarge: '500MBを超えるファイルはアップロードできません',
            pasteImageLimit: '一度に貼り付けできる画像は3枚までです。超過分は無視しました。',
            chatFileLimit: '最大3つまで選択できます',
            download: 'ダウンロード',
            filesTitle: 'ファイル管理',
            chatFileNone: 'ファイルなし',
            filesSearchPlaceholder: 'ファイル検索',
            filesFilterAll: 'すべて',
            filesFilterUpload: 'アップロード',
            filesFilterOutput: '出力',
            skillsTitle: 'カスタムスキル',
            skillName: 'スキル名',
            skillNamePlaceholder: '例: write_summary',
            skillCategory: 'カテゴリ',
            skillCategoryPlaceholder: '例: ブリーフィング',
            skillCategoryDefault: '未分類',
            skillCategoryFilter: 'カテゴリ絞り込み',
            skillCategoryAll: 'すべてのカテゴリ',
            skillDesc: '説明',
            skillDescPlaceholder: 'スキルの用途を説明',
            skillTemplate: 'テンプレート',
            skillTemplatePlaceholder: '例: 次の内容を要約してください: {{input}}',
            saveSkill: 'スキルを保存',
            savedSkills: '登録済みスキル',
            editSkill: 'スキルを編集',
            skillTestTitle: 'スキルテスト',
            skillTestSelect: 'スキル選択',
            skillFileSelect: 'ファイル選択',
            skillFileNone: 'ファイルなし',
            skillTestInput: '入力内容',
            skillTestPlaceholder: 'テスト内容を入力',
            runSkill: 'スキルを実行',
            skillTestOutputEmpty: '出力なし',
            skillNotFound: 'スキルが見つかりません',
            skillOutputDownload: '結果をダウンロード',
            skillUsed: '使用したスキル: ',
            skillEnable: '有効化',
            skillDisable: '無効化'
        },
        ko: {
            loading: '생각 중...',
            send: '전송',
            refreshThinking: '새로고침',
            thinkingLogsTitle: '사고 로그',
            configUnavailable: '구성 불가',
            unknownError: '알 수 없는 오류',
            connectionFailed: '연결 실패: ',
            welcomeTitle: '환영합니다! Claude Code 스타일 AI 코딩 에이전트입니다.',
            welcomeDesc: '코딩 작업, 파일 작업 등을 도와드립니다.',
            placeholder: '메시지를 입력하세요...',
            configLabel: '모델: ',
            savingConfig: '저장 중...',
            configSaved: '저장 완료',
            configFailed: '저장 실패',
            switchingModel: '전환 중...',
            modelSwitched: '전환 완료',
            deleting: '삭제 중...',
            modelDeleted: '삭제 완료',
            loadingLogs: '로그 불러오는 중...',
            loadingModels: '모델 목록 불러오는 중...',
            noModels: '저장된 모델 없음',
            use: '사용',
            delete: '삭제',
            confirmDelete: '이 모델을 삭제하시겠습니까?',
            tabChat: '대화',
            tabFiles: '파일',
            tabSettings: '모델',
            tabLogs: '로그',
            tabTokens: '비용',
            tabSkills: '스킬',
            addNewModel: '새 모델 설정 추가',
            addNewModelButton: '모델 추가',
            editModelTitle: '모델 설정 수정',
            configName: '설정 이름',
            configNamePlaceholder: '예: claude-sonnet',
            modelId: 'Model ID',
            modelIdPlaceholder: '예: claude-sonnet-4-20250514',
            apiKey: 'API Key',
            apiKeyPlaceholder: 'sk-xxx',
            apiUrl: 'API 주소 (선택)',
            apiUrlPlaceholder: 'https://api.anthropic.com',
            proxyHost: '프록시 호스트 (선택)',
            proxyHostPlaceholder: '127.0.0.1',
            proxyPort: '프록시 포트 (선택)',
            proxyPortPlaceholder: '10809',
            testConfig: '모델 테스트',
            saveConfig: '저장',
            savedModels: '저장된 모델',
            inputTokens: '입력 토큰',
            outputTokens: '출력 토큰',
            totalTokens: '총 토큰',
            estCost: '예상 비용',
            tokenDetails: '토큰 상세',
            loadingTokens: '불러오는 중...',
            commandOnly: '명령만 표시',
            collapseOutput: '출력 기본 접기',
            expand: '펼치기',
            collapse: '접기',
            commandLabel: '명령',
            recentChats: '최근 대화',
            newChat: '새로 만들기',
            emptyChats: '대화 없음',
            chatMenu: '대화',
            deleteChat: '대화 삭제',
            confirmDeleteChat: '현재 대화를 삭제할까요?',
            uploadFile: '파일 업로드',
            uploadShort: '업로드',
            uploading: '업로드 중...',
            fileTooLarge: '500MB를 초과한 파일은 업로드할 수 없습니다',
            pasteImageLimit: '한 번에 최대 3장의 이미지만 붙여넣을 수 있습니다. 초과분은 무시되었습니다.',
            chatFileLimit: '최대 3개 파일까지 선택할 수 있습니다',
            download: '다운로드',
            filesTitle: '파일 관리',
            chatFileNone: '파일 없음',
            filesSearchPlaceholder: '파일 검색',
            filesFilterAll: '전체',
            filesFilterUpload: '업로드',
            filesFilterOutput: '출력',
            skillsTitle: '사용자 스킬',
            skillName: '스킬 이름',
            skillNamePlaceholder: '예: write_summary',
            skillCategory: '분류',
            skillCategoryPlaceholder: '예: 브리핑',
            skillCategoryDefault: '미분류',
            skillCategoryFilter: '분류 필터',
            skillCategoryAll: '전체 분류',
            skillDesc: '설명',
            skillDescPlaceholder: '스킬 용도를 설명',
            skillTemplate: '템플릿',
            skillTemplatePlaceholder: '예: 다음 내용을 요약하세요: {{input}}',
            saveSkill: '스킬 저장',
            savedSkills: '등록된 스킬',
            editSkill: '스킬 편집',
            skillTestTitle: '스킬 테스트',
            skillTestSelect: '스킬 선택',
            skillFileSelect: '파일 선택',
            skillFileNone: '파일 없음',
            skillTestInput: '입력 내용',
            skillTestPlaceholder: '테스트 내용을 입력',
            runSkill: '스킬 실행',
            skillTestOutputEmpty: '출력 없음',
            skillNotFound: '스킬을 찾을 수 없습니다',
            skillOutputDownload: '결과 다운로드',
            skillUsed: '사용한 스킬: ',
            skillEnable: '활성화',
            skillDisable: '비활성화'
        },
        fr: {
            loading: 'Réflexion...',
            send: 'Envoyer',
            refreshThinking: 'Rafraîchir',
            thinkingLogsTitle: 'Journal de réflexion',
            configUnavailable: 'Config indisponible',
            unknownError: 'Erreur inconnue',
            connectionFailed: 'Connexion échouée : ',
            welcomeTitle: 'Bienvenue ! Assistant de code de type Claude Code.',
            welcomeDesc: 'Je peux aider avec le code, les fichiers, etc.',
            placeholder: 'Saisissez votre message...',
            configLabel: 'Modèle : ',
            savingConfig: 'Enregistrement...',
            configSaved: 'Configuration enregistrée',
            configFailed: 'Échec de l’enregistrement',
            switchingModel: 'Changement...',
            modelSwitched: 'Modèle changé',
            deleting: 'Suppression...',
            modelDeleted: 'Configuration supprimée',
            loadingLogs: 'Chargement des logs...',
            loadingModels: 'Chargement des modèles...',
            noModels: 'Aucun modèle enregistré',
            use: 'Utiliser',
            delete: 'Supprimer',
            confirmDelete: 'Supprimer ce modèle ?',
            tabChat: 'Chat',
            tabFiles: 'Fichiers',
            tabSettings: 'Modèle',
            tabLogs: 'Logs',
            tabTokens: 'Coût',
            tabSkills: 'Compétences',
            addNewModel: 'Ajouter une config modèle',
            addNewModelButton: 'Ajouter un modèle',
            editModelTitle: 'Modifier la configuration du modèle',
            configName: 'Nom de config',
            configNamePlaceholder: 'ex: claude-sonnet',
            modelId: 'Model ID',
            modelIdPlaceholder: 'ex: claude-sonnet-4-20250514',
            apiKey: 'API Key',
            apiKeyPlaceholder: 'sk-xxx',
            apiUrl: 'URL API (optionnel)',
            apiUrlPlaceholder: 'https://api.anthropic.com',
            proxyHost: 'Hôte proxy (optionnel)',
            proxyHostPlaceholder: '127.0.0.1',
            proxyPort: 'Port proxy (optionnel)',
            proxyPortPlaceholder: '10809',
            testConfig: 'Tester le modèle',
            saveConfig: 'Enregistrer',
            savedModels: 'Modèles enregistrés',
            inputTokens: 'Tokens entrée',
            outputTokens: 'Tokens sortie',
            totalTokens: 'Total tokens',
            estCost: 'Coût estimé',
            tokenDetails: 'Détails tokens',
            loadingTokens: 'Chargement...',
            commandOnly: 'Afficher uniquement les commandes',
            collapseOutput: 'Réduire la sortie par défaut',
            expand: 'Développer',
            collapse: 'Réduire',
            commandLabel: 'Commande',
            recentChats: 'Conversations récentes',
            newChat: 'Nouveau',
            emptyChats: 'Aucune conversation',
            chatMenu: 'Chat',
            deleteChat: 'Supprimer la conversation',
            confirmDeleteChat: 'Supprimer la conversation actuelle ?',
            uploadFile: 'Téléverser un fichier',
            uploadShort: 'Téléverser',
            uploading: 'Téléversement...',
            fileTooLarge: 'Le fichier dépasse 500MB',
            pasteImageLimit: 'Vous pouvez coller au maximum 3 images à la fois. Les images en trop ont été ignorées.',
            chatFileLimit: 'Sélectionnez jusqu’à 3 fichiers',
            download: 'Télécharger',
            filesTitle: 'Gestion des fichiers',
            chatFileNone: 'Aucun fichier',
            filesSearchPlaceholder: 'Rechercher des fichiers',
            filesFilterAll: 'Tous',
            filesFilterUpload: 'Téléversements',
            filesFilterOutput: 'Résultats',
            skillsTitle: 'Compétences personnalisées',
            skillName: 'Nom de compétence',
            skillNamePlaceholder: 'ex: write_summary',
            skillCategory: 'Catégorie',
            skillCategoryPlaceholder: 'ex: Briefing',
            skillCategoryDefault: 'Non classé',
            skillCategoryFilter: 'Filtre de catégorie',
            skillCategoryAll: 'Toutes les catégories',
            skillDesc: 'Description',
            skillDescPlaceholder: 'Décrire la compétence',
            skillTemplate: 'Modèle',
            skillTemplatePlaceholder: 'ex: Résumez le contenu suivant : {{input}}',
            saveSkill: 'Enregistrer la compétence',
            savedSkills: 'Compétences enregistrées',
            editSkill: 'Modifier',
            skillTestTitle: 'Test de compétence',
            skillTestSelect: 'Choisir une compétence',
            skillFileSelect: 'Choisir un fichier',
            skillFileNone: 'Aucun fichier',
            skillTestInput: 'Entrée',
            skillTestPlaceholder: 'Saisir le contenu de test',
            runSkill: 'Exécuter',
            skillTestOutputEmpty: 'Aucun résultat',
            skillNotFound: 'Compétence introuvable',
            skillOutputDownload: 'Télécharger le résultat',
            skillUsed: 'Compétence utilisée : ',
            skillEnable: 'Activer',
            skillDisable: 'Désactiver'
        }
    };
    
    // DOM Elements
    // DOM Elements - will be initialized in init()
    let chatContainer = null;
    let userInput = null;
    let sendBtn = null;
    let refreshThinkingBtnEl = null;
    let configInfo = null;
    let langSelect = null;
    let themeSelect = null;
    let modelSelect = null;
    let baseUrlPreset = null;
    let logsContentEl = null;
    let logsGutterEl = null;
    let logsGutterInnerEl = null;
    let sidebar = null;
    let sidebarToggle = null;
    let sessionListEl = null;
    let newSessionBtn = null;
    let sessionMenuBtn = null;
    let sessionMenuPanel = null;
    let chatFileSelectEl = null;
    let chatUploadBtnEl = null;
    let chatUploadInputEl = null;
    let chatFilePreviewEl = null;
    let chatFilePreviewListEl = null;
    let chatFilePreviewCloseEl = null;
    let fileUploadBtnEl = null;
    let fileUploadInputEl = null;
    let fileSearchInputEl = null;
    let fileFilterSelectEl = null;
    let fileListEl = null;
    let skillUploadBtnEl = null;
    let skillFileInputEl = null;
    let skillTestCategoryFilterEl = null;
    let skillFormSectionEl = null;
    let skillTestSectionEl = null;
    let showSkillFormBtnEl = null;
    let showSkillTestBtnEl = null;
    let modelCreateSectionEl = null;
    let showModelFormBtnEl = null;
    let skillModalEl = null;
    let skillModalTitleEl = null;
    let skillModalCloseEl = null;
    let modelModalEl = null;
    let modelModalCloseEl = null;
    let tokenPricingEl = null;
    let commandOnly = false;
    let commandCollapse = true;
    let uiThinkingMessage = '';
    let uiWelcomeMessage = '';
    let lastThinkingLogContent = '';
    let sessions = [];
    let currentSessionKey = null;
    let skillCache = [];
    let uploadedFiles = [];
    let allFiles = [];
    let lastUploadedFileId = '';
    let editingModelOriginalName = '';
    
    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', init);
    } else {
        // DOM already loaded
        init();
    }
    
    function init() {
        // Initialize DOM element references
        chatContainer = document.getElementById('chat-container');
        userInput = document.getElementById('user-input');
        sendBtn = document.getElementById('send-btn');
        refreshThinkingBtnEl = document.getElementById('refresh-thinking-btn');
        configInfo = document.getElementById('config-info');
        modelSelect = document.getElementById('model-select');
        langSelect = document.getElementById('lang-select');
        themeSelect = document.getElementById('theme-select');
        sidebar = document.getElementById('sidebar');
        sidebarToggle = document.getElementById('sidebar-toggle');
        baseUrlPreset = document.getElementById('config-base-url-preset');
        logsContentEl = document.getElementById('logs-content');
        logsGutterEl = document.getElementById('logs-gutter');
        logsGutterInnerEl = document.getElementById('logs-gutter-inner');
        sessionListEl = document.getElementById('session-list');
        newSessionBtn = document.getElementById('new-session-btn');
        sessionMenuBtn = document.getElementById('session-menu-btn');
        sessionMenuPanel = document.getElementById('session-menu-panel');
        chatFileSelectEl = document.getElementById('chat-file-select');
        chatUploadBtnEl = document.getElementById('chat-upload-btn');
        chatUploadInputEl = document.getElementById('chat-upload-input');
        chatFilePreviewEl = document.getElementById('chat-file-preview');
        chatFilePreviewListEl = document.getElementById('chat-file-preview-list');
        chatFilePreviewCloseEl = document.getElementById('chat-file-preview-close');
        fileUploadBtnEl = document.getElementById('file-upload-btn');
        fileUploadInputEl = document.getElementById('file-upload-input');
        fileSearchInputEl = document.getElementById('file-search-input');
        fileFilterSelectEl = document.getElementById('file-filter-select');
        fileListEl = document.getElementById('file-list');
        skillUploadBtnEl = document.getElementById('skill-upload-btn');
        skillFileInputEl = document.getElementById('skill-file-input');
        skillTestCategoryFilterEl = document.getElementById('skill-test-category-filter');
        skillFormSectionEl = document.getElementById('skill-custom-section');
        skillTestSectionEl = document.getElementById('skill-test-section');
        showSkillFormBtnEl = document.getElementById('show-skill-form-btn');
        showSkillTestBtnEl = document.getElementById('show-skill-test-btn');
        modelCreateSectionEl = document.getElementById('model-create-section');
        showModelFormBtnEl = document.getElementById('show-model-form-btn');
        skillModalEl = document.getElementById('skill-modal');
        skillModalTitleEl = document.getElementById('skill-modal-title');
        skillModalCloseEl = document.getElementById('skill-modal-close');
        modelModalEl = document.getElementById('model-modal');
        modelModalCloseEl = document.getElementById('model-modal-close');
        tokenPricingEl = document.getElementById('token-pricing-content');
        
        // Initialize tab navigation first (independent of chat elements)
        setupTabs();
        
        // Check if essential chat elements exist
        if (!userInput || !sendBtn) {
            console.error('Required DOM elements not found - chat features disabled');
            // Don't return - continue with other initialization
        } else {
            // Event listeners for chat
            sendBtn.addEventListener('click', sendMessage);
            if (refreshThinkingBtnEl) {
                refreshThinkingBtnEl.addEventListener('click', refreshThinkingLogs);
            }
            userInput.addEventListener('keydown', function(e) {
                if (e.key === 'Enter' && !e.shiftKey) {
                    e.preventDefault();
                    sendMessage();
                }
            });
            
            userInput.addEventListener('paste', function(e) {
                const clipboard = e.clipboardData;
                if (!clipboard || !clipboard.items) {
                    return;
                }
                const images = [];
                const files = [];
                for (let i = 0; i < clipboard.items.length; i++) {
                    const item = clipboard.items[i];
                    if (item && item.kind === 'file' && item.type && item.type.indexOf('image/') === 0) {
                        const file = item.getAsFile();
                        if (file) {
                            images.push(file);
                        }
                    } else if (item && item.kind === 'file') {
                        const file = item.getAsFile();
                        if (file) {
                            files.push(file);
                        }
                    }
                }
                if (!images.length && !files.length) {
                    return;
                }
                e.preventDefault();
                const t = i18n[currentLang];
                let selected = images;
                if (images.length > 3) {
                    addMessage('error', t.pasteImageLimit);
                    selected = images.slice(0, 3);
                }
                if (selected.length) {
                    handlePastedImages(selected);
                }
                if (files.length) {
                    handlePastedFiles(files);
                }
            });
        }
        // Set initial language
        setTheme(currentTheme);
        setLanguage(currentLang);
        
        // Load config
        loadConfig();
        loadModelList();
        loadUploadedFiles();
        loadSessions();
        
        if (newSessionBtn) {
            newSessionBtn.addEventListener('click', function() {
                createNewSession();
            });
        }
        
        
        
        if (langSelect) {
            langSelect.value = currentLang;
            langSelect.addEventListener('change', function() {
                currentLang = this.value;
                localStorage.setItem('lang', currentLang);
                setLanguage(currentLang);
                loadModelList();
                loadLogs();
                loadTokens();
                loadSkills();
            });
        }
        
        if (themeSelect) {
            const supportedThemes = ['light', 'dark'];
            if (!supportedThemes.includes(currentTheme)) {
                currentTheme = 'light';
                localStorage.setItem('theme', currentTheme);
            }
            themeSelect.value = currentTheme;
            themeSelect.addEventListener('change', function() {
                currentTheme = this.value;
                localStorage.setItem('theme', currentTheme);
                setTheme(currentTheme);
            });
        }
        
        if (sidebarToggle && sidebar) {
            sidebarToggle.addEventListener('click', function() {
                sidebar.classList.toggle('collapsed');
            });
        }

        if (skillTestCategoryFilterEl) {
            skillTestCategoryFilterEl.addEventListener('change', function() {
                updateSkillTestSelect(skillCache);
            });
        }
        
        if (modelSelect) {
            modelSelect.addEventListener('change', function() {
                const name = this.value;
                if (name) {
                    useModel(name);
                }
            });
        }
        
        if (baseUrlPreset) {
            baseUrlPreset.addEventListener('change', function() {
                const url = this.value;
                if (url) {
                    document.getElementById('config-base-url').value = url;
                }
            });
        }
        
        if (logsContentEl && logsGutterInnerEl) {
            logsContentEl.addEventListener('scroll', function() {
                logsGutterInnerEl.style.transform = 'translateY(' + (-logsContentEl.scrollTop) + 'px)';
            });
        }
        
        // Model config save button
        // Model config test button
        document.getElementById('test-config-btn').addEventListener('click', function() {
            window.testModelConfig();
        });
        document.getElementById('save-config-btn').addEventListener('click', saveModelConfig);
        const saveSkillBtn = document.getElementById('save-skill-btn');
        if (saveSkillBtn) {
            saveSkillBtn.addEventListener('click', saveSkill);
        }
        const runSkillBtn = document.getElementById('run-skill-btn');
        if (runSkillBtn) {
            runSkillBtn.addEventListener('click', runSkillTest);
        }
        if (showSkillFormBtnEl) {
            showSkillFormBtnEl.addEventListener('click', function() {
                showSkillForm();
            });
        }
        if (showSkillTestBtnEl) {
            showSkillTestBtnEl.addEventListener('click', function() {
                showSkillTest();
            });
        }
        if (showModelFormBtnEl) {
            showModelFormBtnEl.addEventListener('click', function() {
                showModelForm();
            });
        }
        if (skillModalCloseEl) {
            skillModalCloseEl.addEventListener('click', function() {
                closeSkillModal();
            });
        }
        if (modelModalCloseEl) {
            modelModalCloseEl.addEventListener('click', function() {
                closeModelModal();
            });
        }
        if (skillModalEl) {
            skillModalEl.addEventListener('click', function(event) {
                if (event.target === skillModalEl) {
                    closeSkillModal();
                }
            });
        }
        if (modelModalEl) {
            modelModalEl.addEventListener('click', function(event) {
                if (event.target === modelModalEl) {
                    closeModelModal();
                }
            });
        }
        if (fileUploadBtnEl && fileUploadInputEl) {
            fileUploadBtnEl.addEventListener('click', function() {
                fileUploadInputEl.click();
            });
            fileUploadInputEl.addEventListener('change', function() {
                if (this.files && this.files.length > 0) {
                    uploadFile(this.files[0]);
                }
            });
        }
        if (chatUploadBtnEl && chatUploadInputEl) {
            chatUploadBtnEl.addEventListener('click', function() {
                if (chatFileSelectEl && chatFileSelectEl.classList.contains('hidden')) {
                    toggleChatFileSelect(true);
                    chatFileSelectEl.focus();
                    return;
                }
                chatUploadInputEl.click();
            });
            chatUploadInputEl.addEventListener('change', function() {
                if (this.files && this.files.length > 0) {
                    uploadFile(this.files[0]).then(function() {
                        toggleChatFileSelect(true);
                    });
                }
            });
        }
        if (chatFileSelectEl) {
            chatFileSelectEl.addEventListener('change', function() {
                enforceChatFileLimit();
                renderChatFilePreview();
            });
        }
        if (chatFilePreviewCloseEl) {
            chatFilePreviewCloseEl.addEventListener('click', function() {
                if (chatFileSelectEl) {
                    Array.from(chatFileSelectEl.options || []).forEach(option => {
                        option.selected = false;
                    });
                }
                renderChatFilePreview([]);
            });
        }
        if (chatFilePreviewListEl) {
            chatFilePreviewListEl.addEventListener('click', function(event) {
                const target = event.target;
                if (!target || !target.classList || !target.classList.contains('chat-file-chip-remove')) {
                    return;
                }
                const encodedId = target.getAttribute('data-id');
                if (!encodedId || !chatFileSelectEl) {
                    return;
                }
                const id = decodeURIComponent(encodedId);
                Array.from(chatFileSelectEl.options || []).forEach(option => {
                    if (decodeURIComponent(option.value) === id) {
                        option.selected = false;
                    }
                });
                renderChatFilePreview();
            });
        }
        if (fileSearchInputEl) {
            fileSearchInputEl.addEventListener('input', function() {
                renderFileList();
            });
        }
        if (fileFilterSelectEl) {
            fileFilterSelectEl.addEventListener('change', function() {
                renderFileList();
            });
        }
        if (fileListEl) {
            fileListEl.addEventListener('click', function(event) {
                const target = event.target;
                if (!target || !target.classList || !target.classList.contains('delete-btn')) {
                    return;
                }
                const id = target.getAttribute('data-id') || '';
                const name = target.getAttribute('data-name') || '';
                if (id) {
                    deleteFile(id, name);
                }
            });
        }
        if (sessionMenuBtn) {
            sessionMenuBtn.addEventListener('click', function() {
                toggleSessionMenu();
            });
        }
        if (skillUploadBtnEl && skillFileInputEl) {
            skillUploadBtnEl.addEventListener('click', function() {
                skillFileInputEl.click();
            });
            skillFileInputEl.addEventListener('change', function() {
                if (this.files && this.files.length > 0) {
                    uploadFile(this.files[0]);
                }
            });
        }
        document.addEventListener('click', function(event) {
            if (!chatFileSelectEl || !chatUploadBtnEl) {
                return;
            }
            if (chatFileSelectEl.classList.contains('hidden')) {
                return;
            }
            if (chatFileSelectEl.contains(event.target) || chatUploadBtnEl.contains(event.target)) {
                return;
            }
            toggleChatFileSelect(false);
        });
        const skillListEl = document.getElementById('skill-list');
        if (skillListEl) {
            skillListEl.addEventListener('click', function(event) {
                const target = event.target;
                if (!target || !target.classList) {
                    return;
                }
                const action = target.getAttribute('data-action');
                const encodedName = target.getAttribute('data-name');
                if (!action || !encodedName) {
                    return;
                }
                const name = decodeURIComponent(encodedName);
                if (action === 'edit') {
                    editSkillByName(name);
                } else if (action === 'toggle') {
                    toggleSkillEnabled(name);
                } else if (action === 'delete') {
                    deleteSkill(name);
                }
            });
        }
    }
    

    function setupTabs() {
        const tabBtns = document.querySelectorAll('.tab-btn');
        const tabContents = document.querySelectorAll('.tab-content');

        tabBtns.forEach(btn => {
            btn.addEventListener('click', function() {
                const tabId = this.getAttribute('data-tab');
                // Update active tab button
                tabBtns.forEach(b => {
                    b.classList.remove('active');
                });
                this.classList.add('active');
                // Show corresponding content
                let foundContent = false;
                tabContents.forEach(content => {
                    const wasActive = content.classList.contains('active');
                    content.classList.remove('active');
                    content.style.display = 'none'; // Explicitly hide
                    if (content.id === tabId + '-tab') {
                        content.classList.add('active');
                        content.style.display = 'flex'; // Explicitly show as flex
                        foundContent = true;
                    }
                });
                
                if (!foundContent) {
                    console.error(`No tab content found with id: ${tabId + '-tab'}`);
                }
                
                // Load data for the tab
                if (tabId === 'settings') {
                    loadModelList();
                } else if (tabId === 'logs') {
                    // Force a small delay to ensure DOM is updated
                    setTimeout(() => {
                        loadLogs();
                    }, 50);
                } else if (tabId === 'tokens') {
                    loadTokens();
                } else if (tabId === 'files') {
                    loadUploadedFiles();
                } else if (tabId === 'skills') {
                    loadSkills();
                }
            });
        });
    }

    function activateTab(tabId) {
        const tabBtns = document.querySelectorAll('.tab-btn');
        const tabContents = document.querySelectorAll('.tab-content');
        tabBtns.forEach(b => {
            b.classList.remove('active');
            if (b.getAttribute('data-tab') === tabId) {
                b.classList.add('active');
            }
        });
        tabContents.forEach(content => {
            content.classList.remove('active');
            content.style.display = 'none';
            if (content.id === tabId + '-tab') {
                content.classList.add('active');
                content.style.display = 'flex';
            }
        });
        if (tabId === 'settings') {
            loadModelList();
        } else if (tabId === 'logs') {
            setTimeout(() => {
                loadLogs();
            }, 50);
        } else if (tabId === 'tokens') {
            loadTokens();
        } else if (tabId === 'files') {
            loadUploadedFiles();
        } else if (tabId === 'skills') {
            loadSkills();
        }
    }
    
    function setLanguage(lang) {
        const t = i18n[lang];
        
        // Update placeholder
        userInput.placeholder = t.placeholder;
        
        // Update send button
        sendBtn.textContent = t.send;
        if (refreshThinkingBtnEl) {
            refreshThinkingBtnEl.textContent = '⟳';
            refreshThinkingBtnEl.title = t.refreshThinking;
            refreshThinkingBtnEl.setAttribute('aria-label', t.refreshThinking);
        }
        
        // Update welcome message
        const welcomeEl = document.querySelector('.message.welcome');
        if (welcomeEl) {
            welcomeEl.innerHTML = uiWelcomeMessage || (t.welcomeTitle + '\n' + t.welcomeDesc);
        }
        
        // Update tab buttons
        document.querySelectorAll('.tab-btn').forEach(btn => {
            const tabId = btn.getAttribute('data-tab');
            const label = btn.querySelector('.tab-label');
            if (label) {
                if (tabId === 'chat') label.textContent = t.tabChat;
                if (tabId === 'files') label.textContent = t.tabFiles;
                if (tabId === 'settings') label.textContent = t.tabSettings;
                if (tabId === 'logs') label.textContent = t.tabLogs;
                if (tabId === 'tokens') label.textContent = t.tabTokens;
                if (tabId === 'skills') label.textContent = t.tabSkills;
            }
        });
        
        // Update settings labels
        const settingsHeaders = document.querySelectorAll('#settings-tab h3');
        if (settingsHeaders[0]) settingsHeaders[0].textContent = t.savedModels;
        const modelModalTitle = document.querySelector('#model-modal h3');
        if (modelModalTitle) modelModalTitle.textContent = t.addNewModel;
        if (showModelFormBtnEl) {
            showModelFormBtnEl.textContent = t.addNewModelButton || t.addNewModel;
        }
        const modelLabels = document.querySelectorAll('#model-modal .form-group label');
        if (modelLabels[0]) modelLabels[0].textContent = t.configName;
        if (modelLabels[1]) modelLabels[1].textContent = t.modelId;
        if (modelLabels[2]) modelLabels[2].textContent = t.quickPreset || (currentLang === 'zh' ? '快速预设' : 'Quick Preset');
        if (modelLabels[3]) modelLabels[3].textContent = t.apiKey;
        if (modelLabels[4]) modelLabels[4].textContent = t.apiUrl;
        if (modelLabels[5]) modelLabels[5].textContent = t.proxyHost;
        if (modelLabels[6]) modelLabels[6].textContent = t.proxyPort;
        const configNameInput = document.getElementById('config-name');
        if (configNameInput) configNameInput.placeholder = t.configNamePlaceholder;
        const configModelInput = document.getElementById('config-model');
        if (configModelInput) configModelInput.placeholder = t.modelIdPlaceholder;
        const configKeyInput = document.getElementById('config-api-key');
        if (configKeyInput) configKeyInput.placeholder = t.apiKeyPlaceholder;
        const configUrlInput = document.getElementById('config-base-url');
        if (configUrlInput) configUrlInput.placeholder = t.apiUrlPlaceholder;
        const configProxyHostInput = document.getElementById('config-proxy-host');
        if (configProxyHostInput) configProxyHostInput.placeholder = t.proxyHostPlaceholder;
        const configProxyPortInput = document.getElementById('config-proxy-port');
        if (configProxyPortInput) configProxyPortInput.placeholder = t.proxyPortPlaceholder;
        const saveConfigBtn = document.getElementById('save-config-btn');
        if (saveConfigBtn) saveConfigBtn.textContent = t.saveConfig;
        const testConfigBtn = document.getElementById('test-config-btn');
        if (testConfigBtn) testConfigBtn.textContent = t.testConfig || (currentLang === 'zh' ? '测试模型' : 'Test Model');

        const skillsTab = document.getElementById('skills-tab');
        if (skillsTab) {
            const skillHeaders = skillsTab.querySelectorAll('h3');
            if (skillHeaders[0]) skillHeaders[0].textContent = t.savedSkills;
        }
        if (skillModalEl) {
            const skillHeaders = skillModalEl.querySelectorAll('h3');
            if (skillHeaders[0]) skillHeaders[0].textContent = t.skillsTitle;
            if (skillHeaders[1]) skillHeaders[1].textContent = t.skillTestTitle;
            const skillLabels = skillModalEl.querySelectorAll('.form-group label');
            const skillNameLabel = skillLabels[0];
            const skillCategoryLabel = skillLabels[1];
            const skillDescLabel = skillLabels[2];
            const skillTemplateLabel = skillLabels[3];
            const skillFilterLabel = skillLabels[4];
            const skillTestSelectLabel = skillLabels[5];
            const skillFileSelectLabel = skillLabels[6];
            const skillTestInputLabel = skillLabels[7];
            if (skillNameLabel) skillNameLabel.textContent = t.skillName;
            if (skillCategoryLabel) skillCategoryLabel.textContent = t.skillCategory;
            if (skillDescLabel) skillDescLabel.textContent = t.skillDesc;
            if (skillTemplateLabel) skillTemplateLabel.textContent = t.skillTemplate;
            if (skillFilterLabel) skillFilterLabel.textContent = t.skillCategoryFilter;
            if (skillTestSelectLabel) skillTestSelectLabel.textContent = t.skillTestSelect;
            if (skillFileSelectLabel) skillFileSelectLabel.textContent = t.skillFileSelect;
            if (skillTestInputLabel) skillTestInputLabel.textContent = t.skillTestInput;
            const skillNameInput = document.getElementById('skill-name');
            const skillCategoryInput = document.getElementById('skill-category');
            const skillDescInput = document.getElementById('skill-desc');
            const skillTemplateInput = document.getElementById('skill-template');
            if (skillNameInput) skillNameInput.placeholder = t.skillNamePlaceholder;
            if (skillCategoryInput) skillCategoryInput.placeholder = t.skillCategoryPlaceholder;
            if (skillDescInput) skillDescInput.placeholder = t.skillDescPlaceholder;
            if (skillTemplateInput) skillTemplateInput.placeholder = t.skillTemplatePlaceholder;
            const saveSkillBtn = document.getElementById('save-skill-btn');
            if (saveSkillBtn) saveSkillBtn.textContent = t.saveSkill;
            const skillTestInput = document.getElementById('skill-test-input');
            if (skillTestInput) skillTestInput.placeholder = t.skillTestPlaceholder;
            const runSkillBtn = document.getElementById('run-skill-btn');
            if (runSkillBtn) runSkillBtn.textContent = t.runSkill;
            const skillUploadBtn = document.getElementById('skill-upload-btn');
            if (skillUploadBtn) skillUploadBtn.textContent = t.uploadFile;
            const skillTestOutput = document.getElementById('skill-test-output');
            if (skillTestOutput && (!skillTestOutput.textContent || skillTestOutput.textContent === '暂无输出' || skillTestOutput.textContent === 'No output yet')) {
                skillTestOutput.textContent = t.skillTestOutputEmpty;
            }
            const skillOutputDownload = document.getElementById('skill-output-download');
            if (skillOutputDownload) skillOutputDownload.textContent = t.skillOutputDownload;
        }
        
        const filesTab = document.getElementById('files-tab');
        if (filesTab) {
            const fileHeader = filesTab.querySelector('h3');
            if (fileHeader) fileHeader.textContent = t.filesTitle;
            const uploadBtn = document.getElementById('file-upload-btn');
            if (uploadBtn) uploadBtn.textContent = t.uploadFile;
            if (fileSearchInputEl) fileSearchInputEl.placeholder = t.filesSearchPlaceholder;
            if (fileFilterSelectEl) {
                const options = fileFilterSelectEl.querySelectorAll('option');
                if (options[0]) options[0].textContent = t.filesFilterAll;
                if (options[1]) options[1].textContent = t.filesFilterUpload;
                if (options[2]) options[2].textContent = t.filesFilterOutput;
            }
        }
        updateChatUploadButtonText();
        
        // Update token labels
        document.querySelectorAll('.token-card .label')[0].textContent = t.inputTokens;
        document.querySelectorAll('.token-card .label')[1].textContent = t.outputTokens;
        document.querySelectorAll('.token-card .label')[2].textContent = t.totalTokens;
        document.querySelectorAll('.token-card .label')[3].textContent = t.estCost;
        document.querySelector('.token-detail h4').textContent = t.tokenDetails;
        
        
        if (newSessionBtn) {
            newSessionBtn.textContent = '＋';
            newSessionBtn.setAttribute('title', t.newChat);
            newSessionBtn.setAttribute('aria-label', t.newChat);
        }
        updateChatFileSelect();
        updateSkillFileSelect();
        renderFileList();
        renderSessionList();
        renderCurrentSession();
        
        if (sidebarToggle && sidebar) {
            sidebarToggle.setAttribute('title', lang === 'zh' ? '折叠侧边栏' : 'Toggle sidebar');
        }
    }
    
    function setTheme(theme) {
        document.body.classList.remove('theme-light', 'theme-dark');
        document.body.classList.add('theme-' + theme);
    }

    function loadSessions() {
        const saved = localStorage.getItem('chatSessions');
        if (saved) {
            try {
                const parsed = JSON.parse(saved);
                if (Array.isArray(parsed)) {
                    sessions = parsed;
                }
            } catch (e) {
                sessions = [];
            }
        }
        sessions = sessions.map(s => {
            const normalized = Object.assign({}, s);
            if (!Array.isArray(normalized.messages)) {
                normalized.messages = [];
            }
            if (typeof normalized.defaultTitle !== 'boolean') {
                normalized.defaultTitle = !normalized.title;
            }
            if (!normalized.updatedAt) {
                normalized.updatedAt = Date.now();
            }
            return normalized;
        });
        if (!sessions.length) {
            createNewSession(true);
            return;
        }
        const savedKey = localStorage.getItem('currentSessionKey');
        if (savedKey && sessions.some(s => s.key === savedKey)) {
            currentSessionKey = savedKey;
        } else {
            currentSessionKey = sessions[0].key;
        }
        const current = getCurrentSession();
        sessionId = current ? current.sessionId : null;
        renderSessionList();
        renderCurrentSession();
    }

    function saveSessions() {
        if (sessions.length > 50) {
            sessions = sessions.slice(0, 50);
        }
        localStorage.setItem('chatSessions', JSON.stringify(sessions));
        if (currentSessionKey) {
            localStorage.setItem('currentSessionKey', currentSessionKey);
        }
    }

    function createNewSession(skipSave) {
        const t = i18n[currentLang];
        const key = 's-' + Date.now();
        const session = {
            key: key,
            title: t.newChat,
            defaultTitle: true,
            messages: [],
            sessionId: null,
            updatedAt: Date.now()
        };
        sessions.unshift(session);
        currentSessionKey = key;
        sessionId = null;
        renderSessionList();
        renderCurrentSession();
        if (!skipSave) {
            saveSessions();
        }
    }

    function getCurrentSession() {
        return sessions.find(s => s.key === currentSessionKey) || null;
    }

    function appendToSession(type, content) {
        const session = getCurrentSession();
        if (!session) {
            return;
        }
        session.messages.push({ type: type, content: content });
        session.updatedAt = Date.now();
        if (type === 'user' && session.defaultTitle) {
            const trimmed = content.trim();
            if (trimmed) {
                session.title = trimmed.length > 24 ? trimmed.slice(0, 24) + '...' : trimmed;
                session.defaultTitle = false;
            }
        }
        saveSessions();
        renderSessionList();
    }

    function renderSessionList() {
        if (!sessionListEl) {
            return;
        }
        const t = i18n[currentLang];
        sessionListEl.innerHTML = '';
        if (!sessions.length) {
            const empty = document.createElement('div');
            empty.className = 'session-item';
            empty.textContent = t.emptyChats;
            sessionListEl.appendChild(empty);
            return;
        }
        const sorted = sessions.slice().sort((a, b) => b.updatedAt - a.updatedAt);
        sorted.forEach(session => {
            const item = document.createElement('div');
            item.className = 'session-item' + (session.key === currentSessionKey ? ' active' : '');
            item.addEventListener('click', function() {
                activateTab('chat');
                switchSession(session.key);
            });
            const main = document.createElement('div');
            main.className = 'session-item-main';
            const title = document.createElement('div');
            title.className = 'session-item-title';
            const fullTitle = session.title || t.newChat;
            title.textContent = fullTitle;
            const tooltipText = fullTitle + '\n' + formatSessionTime(session.updatedAt);
            item.setAttribute('title', tooltipText);
            item.setAttribute('aria-label', tooltipText);
            main.appendChild(title);
            const deleteBtn = document.createElement('button');
            deleteBtn.className = 'session-item-delete';
            deleteBtn.textContent = '×';
            deleteBtn.setAttribute('title', t.deleteChat);
            deleteBtn.setAttribute('aria-label', t.deleteChat);
            deleteBtn.addEventListener('click', function(e) {
                e.stopPropagation();
                deleteSessionByKey(session.key);
            });
            item.appendChild(main);
            item.appendChild(deleteBtn);
            sessionListEl.appendChild(item);
        });
    }

    function renderCurrentSession() {
        if (!chatContainer) {
            return;
        }
        chatContainer.innerHTML = '';
        closeSessionMenu();
        const session = getCurrentSession();
        if (!session) {
            return;
        }
        if (!session.messages.length) {
            const t = i18n[currentLang];
            const welcomeText = uiWelcomeMessage || (t.welcomeTitle + '\n' + t.welcomeDesc);
            addMessage('system', welcomeText, false, 'welcome');
            return;
        }
        session.messages.forEach(msg => {
            if (msg.type === 'command') {
                const blocks = parseToolOutputBlocks(msg.content || '');
                addCommandBlocks(blocks, msg.content, false);
            } else {
                addMessage(msg.type, msg.content, false);
            }
        });
    }

    function switchSession(key) {
        const session = sessions.find(s => s.key === key);
        if (!session) {
            return;
        }
        currentSessionKey = key;
        sessionId = session.sessionId || null;
        renderSessionList();
        renderCurrentSession();
        saveSessions();
    }

    function toggleSessionMenu() {
        if (!sessionMenuPanel) {
            return;
        }
        sessionMenuPanel.classList.toggle('show');
    }

    function closeSessionMenu() {
        if (sessionMenuPanel) {
            sessionMenuPanel.classList.remove('show');
        }
    }

    function deleteSessionByKey(key) {
        const session = sessions.find(item => item.key === key);
        if (!session) {
            return;
        }
        const t = i18n[currentLang];
        if (!confirm(t.confirmDeleteChat)) {
            return;
        }
        const wasCurrent = session.key === currentSessionKey;
        sessions = sessions.filter(item => item.key !== session.key);
        if (!sessions.length) {
            createNewSession();
            return;
        }
        if (wasCurrent) {
            currentSessionKey = sessions[0].key;
            const current = getCurrentSession();
            sessionId = current ? current.sessionId : null;
        }
        saveSessions();
        renderSessionList();
        if (wasCurrent) {
            renderCurrentSession();
        }
    }

    function formatSessionTime(ts) {
        if (!ts) return '';
        const date = new Date(ts);
        const now = new Date();
        const sameDay = date.toDateString() === now.toDateString();
        if (sameDay) {
            return date.toLocaleTimeString(currentLang === 'zh' ? 'zh-CN' : undefined, {
                hour: '2-digit',
                minute: '2-digit'
            });
        }
        return date.toLocaleDateString(currentLang === 'zh' ? 'zh-CN' : undefined);
    }
    
    /**
     * Get display name for model
     */
    function getModelDisplayName(model, baseUrl) {
        if (!model) return '';
        let provider = '';
        
        // Normalize for checking
        const m = model.toLowerCase();
        const b = (baseUrl || '').toLowerCase();
        
        if (m.includes('deepseek') || b.includes('deepseek.com')) provider = 'DeepSeek';
        else if (m.includes('claude') || b.includes('anthropic.com')) provider = 'Claude';
        else if (m.includes('gpt') || b.includes('openai.com')) provider = 'OpenAI';
        else if (m.includes('qwen') || b.includes('aliyuncs.com')) provider = 'Qwen';
        else if (m.includes('glm') || b.includes('bigmodel.cn')) provider = 'GLM';
        
        if (provider) {
            return provider + ' ' + model;
        }
        return model;
    }

    /**
     * Load configuration info
     */
    async function loadConfig() {
        try {
            const response = await fetch(API_BASE + '/config');
            const data = await response.json();
            
            const t = i18n[currentLang];
            const modelName = data.model || (currentLang === 'zh' ? '未配置' : 'unknown');
            currentModelId = data.model || null;
            configInfo.textContent = t.configLabel + modelName;
            uiThinkingMessage = data.uiThinkingMessage || '';
            uiWelcomeMessage = data.uiWelcomeMessage || '';
            if (uiWelcomeMessage) {
                const welcomeEl = document.querySelector('.message.system');
                if (welcomeEl) {
                    welcomeEl.textContent = uiWelcomeMessage;
                }
            }
            syncModelSelect();
        } catch (e) {
            configInfo.textContent = i18n[currentLang].configUnavailable;
        }
    }
    
    /**
     * Load model list
     */
    /**
     * Load model list
     */
    async function loadModelList() {
        const modelListEl = document.getElementById('model-list');
        const t = i18n[currentLang];
        
        try {
            const response = await fetch(API_BASE + '/models');
            const data = await response.json();
            
            if (data.models && data.models.length > 0) {
                modelListEl.innerHTML = data.models.map(name => 
                    '<div class="model-item">' +
                        '<span>' + escapeHtml(name) + '</span>' +
                        '<div class="model-actions">' +
                            '<button class="test-btn" onclick="testModelByName(\'' + escapeHtml(name) + '\')">' + (currentLang === 'zh' ? '测试' : 'Test') + '</button>' +
                            '<button class="edit-btn" onclick="editModelByName(\'' + escapeHtml(name) + '\')">' + (currentLang === 'zh' ? '编辑' : 'Edit') + '</button>' +
                            '<button class="use-btn" onclick="useModel(\'' + escapeHtml(name) + '\')">' + t.use + '</button>' +
                            '<button class="delete-btn" onclick="deleteModel(\'' + escapeHtml(name) + '\')">' + t.delete + '</button>' +
                        '</div>' +
                    '</div>'
                ).join('');
                if (modelSelect) {
                    modelSelect.innerHTML = data.models.map(name =>
                        '<option value="' + escapeHtml(name) + '">' + escapeHtml(name) + '</option>'
                    ).join('');
                    syncModelSelect();
                }
            } else {
                modelListEl.innerHTML = '<div>' + t.noModels + '</div>';
                if (modelSelect) {
                    modelSelect.innerHTML = '<option value="">' + (currentLang === 'zh' ? '暂无模型' : 'No models') + '</option>';
                }
            }
        } catch (e) {
            modelListEl.innerHTML = '<div>' + t.loadingModels + '</div>';
            if (modelSelect) {
                modelSelect.innerHTML = '<option value="">' + t.loadingModels + '</option>';
            }
        }
    }

    async function loadSkills() {
        const skillListEl = document.getElementById('skill-list');
        if (!skillListEl) {
            return;
        }
        const t = i18n[currentLang];
        try {
            const response = await fetch(API_BASE + '/skills');
            const data = await response.json();
            const skills = data.skills || [];
            skillCache = skills;
            updateSkillCategoryFilter(skills, t);
            updateSkillTestSelect(skills);
            if (!skills.length) {
                updateSkillCategoryFilter([], t);
                skillListEl.innerHTML = '<div>' + (currentLang === 'zh' ? '暂无技能' : 'No skills') + '</div>';
                return;
            }
            const grouped = groupSkillsByCategory(skills, t);
            skillListEl.innerHTML = grouped.map(group => {
                const groupTitle = escapeHtml(group.category);
                const groupColor = getCategoryColor(group.category || '');
                const itemsHtml = group.skills.map(skill => {
                    const rawName = skill.name || '';
                    const name = escapeHtml(rawName);
                    const enabled = skill.enabled !== false;
                    const itemClass = enabled ? 'skill-item' : 'skill-item disabled';
                    const toggleLabel = enabled ? t.skillDisable : t.skillEnable;
                    const encodedName = encodeURIComponent(rawName);
                    return '<div class="' + itemClass + '">' +
                        '<div class="skill-info">' +
                            '<div class="skill-name">' + name + '</div>' +
                        '</div>' +
                        '<div class="skill-actions">' +
                            '<button class="edit-btn" data-action="edit" data-name="' + encodedName + '">' + t.editSkill + '</button>' +
                            '<button class="edit-btn" data-action="toggle" data-name="' + encodedName + '">' + toggleLabel + '</button>' +
                            '<button class="delete-btn" data-action="delete" data-name="' + encodedName + '">' + t.delete + '</button>' +
                        '</div>' +
                    '</div>';
                }).join('');
                return '<div class="skill-group">' +
                    '<div class="skill-group-title" style="background:' + groupColor + ';">' + groupTitle + '</div>' +
                    itemsHtml +
                '</div>';
            }).join('');
        } catch (e) {
            skillListEl.innerHTML = '<div>' + (currentLang === 'zh' ? '加载失败' : 'Failed to load') + '</div>';
            updateSkillTestSelect([]);
            updateSkillCategoryFilter([], t);
        }
    }

    function updateSkillTestSelect(skills) {
        const selectEl = document.getElementById('skill-test-select');
        const outputEl = document.getElementById('skill-test-output');
        if (!selectEl) {
            return;
        }
        const t = i18n[currentLang];
        if (!skills || !skills.length) {
            selectEl.innerHTML = '<option value="">' + t.skillNotFound + '</option>';
            if (outputEl) outputEl.textContent = t.skillTestOutputEmpty;
            return;
        }
        let filtered = skills.slice();
        if (skillTestCategoryFilterEl && skillTestCategoryFilterEl.value && skillTestCategoryFilterEl.value !== 'all') {
            const selectedCategory = skillTestCategoryFilterEl.value;
            filtered = filtered.filter(skill => getSkillCategory(skill, t) === selectedCategory);
        }
        if (!filtered.length) {
            selectEl.innerHTML = '<option value="">' + t.skillNotFound + '</option>';
            if (outputEl) outputEl.textContent = t.skillTestOutputEmpty;
            return;
        }
        const grouped = groupSkillsByCategory(filtered, t);
        selectEl.innerHTML = grouped.map(group => {
            const label = escapeHtml(group.category);
            const options = group.skills.map(skill => {
                const name = escapeHtml(skill.name || '');
                return '<option value="' + name + '">' + name + '</option>';
            }).join('');
            return '<optgroup label="' + label + '">' + options + '</optgroup>';
        }).join('');
    }

    function updateSkillCategoryFilter(skills, t) {
        if (!skillTestCategoryFilterEl) {
            return;
        }
        const currentValue = skillTestCategoryFilterEl.value || 'all';
        const categories = [];
        if (skills && skills.length) {
            skills.forEach(skill => {
                const category = getSkillCategory(skill, t);
                if (categories.indexOf(category) === -1) {
                    categories.push(category);
                }
            });
        }
        categories.sort((a, b) => a.localeCompare(b, currentLang));
        skillTestCategoryFilterEl.innerHTML = '<option value="all">' + t.skillCategoryAll + '</option>' +
            categories.map(category => '<option value="' + escapeHtml(category) + '">' + escapeHtml(category) + '</option>').join('');
        const nextValue = categories.indexOf(currentValue) > -1 ? currentValue : 'all';
        skillTestCategoryFilterEl.value = nextValue;
        updateSkillCategoryList(categories);
    }

    function updateSkillCategoryList(categories) {
        const listEl = document.getElementById('skill-category-list');
        if (!listEl) {
            return;
        }
        listEl.innerHTML = (categories || []).map(category => '<option value="' + escapeHtml(category) + '"></option>').join('');
    }

    function groupSkillsByCategory(skills, t) {
        const groups = {};
        skills.forEach(skill => {
            const category = getSkillCategory(skill, t);
            if (!groups[category]) {
                groups[category] = [];
            }
            groups[category].push(skill);
        });
        const sorted = Object.keys(groups).sort((a, b) => a.localeCompare(b, currentLang));
        return sorted.map(category => ({
            category: category,
            skills: groups[category]
        }));
    }

    function getSkillCategory(skill, t) {
        if (skill && skill.category) {
            return skill.category;
        }
        return t.skillCategoryDefault;
    }

    function getCategoryColor(category) {
        const palette = ['#4f46e5', '#0ea5e9', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#14b8a6', '#f97316'];
        let hash = 0;
        for (let i = 0; i < category.length; i++) {
            hash = (hash * 31 + category.charCodeAt(i)) | 0;
        }
        const index = Math.abs(hash) % palette.length;
        return palette[index];
    }

    async function loadUploadedFiles() {
        try {
            const response = await fetch(API_BASE + '/files');
            const data = await response.json();
            const files = data.files || [];
            allFiles = files;
            uploadedFiles = files.filter(file => file.category === 'upload');
            renderFileList();
            updateChatFileSelect(lastUploadedFileId);
            updateSkillFileSelect(lastUploadedFileId);
            lastUploadedFileId = '';
        } catch (e) {
            allFiles = [];
            uploadedFiles = [];
            renderFileList();
            updateChatFileSelect();
            updateSkillFileSelect();
        }
    }

    function renderFileList() {
        if (!fileListEl) {
            return;
        }
        const keyword = fileSearchInputEl ? fileSearchInputEl.value.trim().toLowerCase() : '';
        const filterValue = fileFilterSelectEl ? fileFilterSelectEl.value : 'all';
        let filtered = allFiles.slice();
        if (filterValue && filterValue !== 'all') {
            filtered = filtered.filter(file => file.category === filterValue);
        }
        if (keyword) {
            filtered = filtered.filter(file => {
                const name = (file.originalName || file.name || '').toLowerCase();
                const timeKey = (file.timeKey || '').toLowerCase();
                return name.indexOf(keyword) > -1 || timeKey.indexOf(keyword) > -1;
            });
        }
        if (!filtered.length) {
            fileListEl.innerHTML = '<div>' + (currentLang === 'zh' ? '暂无文件' : 'No files') + '</div>';
            return;
        }
        fileListEl.innerHTML = filtered.map(file => {
            const name = escapeHtml(file.originalName || file.name || '');
            const id = file.id || '';
            const fileUrl = API_BASE + '/files/' + encodeURIComponent(id);
            const icon = getFileTypeIcon(file);
            const iconClass = getFileTypeClass(file);
            let previewHtml = '';
            if (isImageFile(file)) {
                previewHtml = '<div class="file-hover-preview">' +
                    '<img class="file-hover-img" src="' + fileUrl + '" alt="' + name + '">' +
                '</div>';
            }
            return '<div class="skill-item">' +
                '<div class="skill-info">' +
                    '<div class="file-name-wrap">' +
                        '<a class="file-link" href="' + fileUrl + '" target="_blank">' +
                            '<span class="file-type-icon ' + iconClass + '">' + icon + '</span>' +
                            '<span class="file-name-text">' + name + '</span>' +
                        '</a>' +
                        previewHtml +
                    '</div>' +
                '</div>' +
                '<div class="skill-actions">' +
                    '<button class="delete-btn" data-id="' + encodeURIComponent(id) + '" data-name="' + name + '">' + i18n[currentLang].delete + '</button>' +
                '</div>' +
            '</div>';
        }).join('');
    }

    function updateChatFileSelect(selectedIds) {
        if (!chatFileSelectEl) {
            return;
        }
        let selectedList = [];
        if (selectedIds) {
            if (Array.isArray(selectedIds)) {
                selectedList = selectedIds.map(id => encodeURIComponent(id));
            } else {
                selectedList = [encodeURIComponent(selectedIds)];
            }
        } else {
            selectedList = Array.from(chatFileSelectEl.selectedOptions || []).map(option => option.value).filter(Boolean);
        }
        const t = i18n[currentLang];
        if (!uploadedFiles.length) {
            chatFileSelectEl.innerHTML = '<option value="">' + t.chatFileNone + '</option>';
            renderChatFilePreview([]);
            return;
        }
        chatFileSelectEl.innerHTML = '<option value="">' + t.chatFileNone + '</option>' + uploadedFiles.map(file => {
            const name = escapeHtml(file.originalName || file.name || '');
            const id = file.id || '';
            return '<option value="' + encodeURIComponent(id) + '">' + name + '</option>';
        }).join('');
        selectedList.forEach(value => {
            const option = chatFileSelectEl.querySelector('option[value="' + value + '"]');
            if (option) {
                option.selected = true;
            }
        });
        enforceChatFileLimit();
        renderChatFilePreview(selectedList.map(value => decodeURIComponent(value)));
    }

    function toggleChatFileSelect(visible) {
        if (!chatFileSelectEl) {
            return;
        }
        if (visible) {
            chatFileSelectEl.classList.remove('hidden');
        } else {
            chatFileSelectEl.classList.add('hidden');
        }
        renderChatFilePreview();
        updateChatUploadButtonText();
    }

    function renderChatFilePreview(selectedIds) {
        if (!chatFilePreviewEl || !chatFilePreviewListEl) {
            return;
        }
        let selected = selectedIds;
        if (!selected) {
            selected = chatFileSelectEl ? Array.from(chatFileSelectEl.selectedOptions || []).map(option => decodeURIComponent(option.value)).filter(Boolean) : [];
        }
        if (!selected.length) {
            chatFilePreviewListEl.innerHTML = '';
            updateChatFilePreviewVisibility();
            return;
        }
        const idSet = new Set(selected);
        const items = uploadedFiles.filter(file => idSet.has(file.id || ''));
        if (!items.length) {
            chatFilePreviewListEl.innerHTML = '';
            updateChatFilePreviewVisibility();
            return;
        }
        chatFilePreviewListEl.innerHTML = items.map(file => {
            const id = file.id || '';
            const name = escapeHtml(file.originalName || file.name || '');
            const icon = getFileTypeIcon(file);
            const iconClass = getFileTypeClass(file);
            const url = API_BASE + '/files/' + encodeURIComponent(id);
            if (isImageFile(file)) {
                return '<div class="chat-image-item">' +
                    '<a class="chat-image-link" href="' + url + '" target="_blank">' +
                        '<img class="chat-image-thumb" src="' + url + '" alt="' + name + '">' +
                        '<img class="chat-image-hover" src="' + url + '" alt="' + name + '">' +
                    '</a>' +
                    '<div class="chat-image-meta">' +
                        '<div class="chat-image-type">' + name + '</div>' +
                    '</div>' +
                    '<button class="chat-file-chip-remove" type="button" data-id="' + encodeURIComponent(id) + '">×</button>' +
                '</div>';
            }
            return '<div class="chat-file-chip">' +
                '<span class="file-type-icon ' + iconClass + '">' + icon + '</span>' +
                '<span class="chat-file-chip-name">' + name + '</span>' +
                '<button class="chat-file-chip-remove" type="button" data-id="' + encodeURIComponent(id) + '">×</button>' +
            '</div>';
        }).join('');
        updateChatFilePreviewVisibility();
    }

    function updateChatFilePreviewVisibility() {
        if (!chatFilePreviewEl || !chatFilePreviewListEl) {
            return;
        }
        if (chatFilePreviewListEl.innerHTML && chatFilePreviewListEl.innerHTML.trim()) {
            chatFilePreviewEl.classList.remove('hidden');
            if (chatFilePreviewCloseEl) {
                chatFilePreviewCloseEl.classList.remove('hidden');
            }
        } else {
            chatFilePreviewEl.classList.add('hidden');
            if (chatFilePreviewCloseEl) {
                chatFilePreviewCloseEl.classList.add('hidden');
            }
        }
    }

    function updateChatUploadButtonText() {
        if (!chatUploadBtnEl) {
            return;
        }
        const t = i18n[currentLang];
        const isVisible = chatFileSelectEl && !chatFileSelectEl.classList.contains('hidden');
        chatUploadBtnEl.textContent = isVisible ? t.uploadFile : t.uploadShort;
    }

    function isImageFile(file) {
        const name = (file && (file.originalName || file.name)) ? (file.originalName || file.name).toLowerCase() : '';
        return name.endsWith('.png') || name.endsWith('.jpg') || name.endsWith('.jpeg') || name.endsWith('.gif') || name.endsWith('.webp') || name.endsWith('.bmp');
    }

    function enforceChatFileLimit() {
        if (!chatFileSelectEl) {
            return;
        }
        const selected = Array.from(chatFileSelectEl.selectedOptions || []);
        if (selected.length <= 3) {
            return;
        }
        const t = i18n[currentLang];
        selected.slice(3).forEach(option => {
            option.selected = false;
        });
        alert(t.chatFileLimit || '最多选择 3 个文件');
    }

    function isPdfFile(file) {
        const name = (file && (file.originalName || file.name)) ? (file.originalName || file.name).toLowerCase() : '';
        return name.endsWith('.pdf');
    }

    function getFileTypeIcon(file) {
        if (isImageFile(file)) {
            return '🖼️';
        }
        if (isPdfFile(file)) {
            return '📄';
        }
        return '📎';
    }

    function getFileTypeClass(file) {
        if (isImageFile(file)) {
            return 'file-type-image';
        }
        if (isPdfFile(file)) {
            return 'file-type-pdf';
        }
        return 'file-type-other';
    }

    function updateSkillFileSelect(selectedId) {
        const selectEl = document.getElementById('skill-file-select');
        if (!selectEl) {
            return;
        }
        const t = i18n[currentLang];
        if (!uploadedFiles.length) {
            selectEl.innerHTML = '<option value="">' + t.skillFileNone + '</option>';
            return;
        }
        selectEl.innerHTML = '<option value="">' + t.skillFileNone + '</option>' + uploadedFiles.map(file => {
            const name = escapeHtml(file.originalName || file.name || '');
            const id = file.id || '';
            return '<option value="' + encodeURIComponent(id) + '">' + name + '</option>';
        }).join('');
        if (selectedId) {
            selectEl.value = encodeURIComponent(selectedId);
        }
    }

    async function uploadFile(file) {
        const t = i18n[currentLang];
        if (!file) {
            return;
        }
        const maxSize = 500 * 1024 * 1024;
        if (file.size && file.size > maxSize) {
            alert(t.fileTooLarge || (currentLang === 'zh' ? '文件超过500MB，无法上传' : 'File exceeds 500MB limit'));
            return;
        }
        if (fileUploadBtnEl) {
            fileUploadBtnEl.disabled = true;
            fileUploadBtnEl.textContent = t.uploading;
        }
        if (chatUploadBtnEl) {
            chatUploadBtnEl.disabled = true;
            chatUploadBtnEl.textContent = t.uploading;
        }
        if (skillUploadBtnEl) {
            skillUploadBtnEl.disabled = true;
            skillUploadBtnEl.textContent = t.uploading;
        }
        try {
            const formData = new FormData();
            formData.append('file', file);
            const response = await fetch(API_BASE + '/files/upload', {
                method: 'POST',
                body: formData
            });
            if (!response.ok) {
                const errorText = await response.text();
                alert(errorText || t.configFailed);
                return;
            }
            const data = await response.json();
            if (data.success) {
                lastUploadedFileId = data.id || '';
                loadUploadedFiles();
                return data;
            } else {
                alert(data.error || t.configFailed);
            }
        } catch (e) {
            alert(t.configFailed);
        } finally {
            if (fileUploadBtnEl) {
                fileUploadBtnEl.disabled = false;
                fileUploadBtnEl.textContent = t.uploadFile;
            }
            if (chatUploadBtnEl) {
                chatUploadBtnEl.disabled = false;
                updateChatUploadButtonText();
            }
            if (skillUploadBtnEl) {
                skillUploadBtnEl.disabled = false;
                skillUploadBtnEl.textContent = t.uploadFile;
            }
            if (fileUploadInputEl) {
                fileUploadInputEl.value = '';
            }
            if (chatUploadInputEl) {
                chatUploadInputEl.value = '';
            }
            if (skillFileInputEl) {
                skillFileInputEl.value = '';
            }
        }
    }

    function editSkillByName(name) {
        const skill = skillCache.find(item => item.name === name);
        if (!skill) {
            return;
        }
        showSkillForm();
        const nameInput = document.getElementById('skill-name');
        const categoryInput = document.getElementById('skill-category');
        const descInput = document.getElementById('skill-desc');
        const templateInput = document.getElementById('skill-template');
        if (nameInput) nameInput.value = skill.name || '';
        if (categoryInput) categoryInput.value = skill.category || '';
        if (descInput) descInput.value = skill.description || '';
        if (templateInput) templateInput.value = skill.template || '';
    }

    async function saveSkill() {
        const t = i18n[currentLang];
        const nameInput = document.getElementById('skill-name');
        const categoryInput = document.getElementById('skill-category');
        const descInput = document.getElementById('skill-desc');
        const templateInput = document.getElementById('skill-template');
        const saveBtn = document.getElementById('save-skill-btn');
        if (!nameInput) {
            return;
        }
        const name = nameInput.value.trim();
        if (!name) {
            alert(currentLang === 'zh' ? '请填写技能名称' : 'Please enter a skill name');
            return;
        }
        const category = categoryInput ? categoryInput.value.trim() : '';
        const description = descInput ? descInput.value.trim() : '';
        const template = templateInput ? templateInput.value.trim() : '';
        if (saveBtn) {
            saveBtn.disabled = true;
            saveBtn.textContent = t.savingConfig;
        }
        try {
            const response = await fetch(API_BASE + '/skills', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    name: name,
                    category: category,
                    description: description,
                    template: template
                })
            });
            const data = await response.json();
            if (data.success) {
                if (nameInput) nameInput.value = '';
                if (categoryInput) categoryInput.value = '';
                if (descInput) descInput.value = '';
                if (templateInput) templateInput.value = '';
                loadSkills();
            } else {
                alert(data.error || t.configFailed);
            }
        } catch (e) {
            alert(t.configFailed);
        } finally {
            if (saveBtn) {
                saveBtn.disabled = false;
                saveBtn.textContent = t.saveSkill;
            }
        }
    }

    async function runSkillTest() {
        const t = i18n[currentLang];
        showSkillTest();
        const selectEl = document.getElementById('skill-test-select');
        const fileSelectEl = document.getElementById('skill-file-select');
        const inputEl = document.getElementById('skill-test-input');
        const outputEl = document.getElementById('skill-test-output');
        const downloadEl = document.getElementById('skill-output-download');
        const runBtn = document.getElementById('run-skill-btn');
        if (!selectEl) {
            return;
        }
        const name = selectEl.value;
        if (!name) {
            if (outputEl) outputEl.textContent = t.skillNotFound;
            return;
        }
        if (runBtn) {
            runBtn.disabled = true;
            runBtn.textContent = t.loading;
        }
        if (outputEl) outputEl.textContent = t.loading;
        if (downloadEl) downloadEl.style.display = 'none';
        let fileId = '';
        if (fileSelectEl && fileSelectEl.value) {
            fileId = decodeURIComponent(fileSelectEl.value);
        }
        try {
            const response = await fetch(API_BASE + '/skills/run', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    name: name,
                    input: inputEl ? inputEl.value : '',
                    fileId: fileId || null,
                    saveOutput: !!fileId
                })
            });
            const data = await response.json();
            if (data.success) {
                if (outputEl) outputEl.textContent = data.output || '';
                if (data.outputFileId && downloadEl) {
                    downloadEl.href = API_BASE + '/files/' + encodeURIComponent(data.outputFileId);
                    downloadEl.style.display = 'inline-block';
                }
            } else {
                if (outputEl) outputEl.textContent = data.error || t.configFailed;
            }
        } catch (e) {
            if (outputEl) outputEl.textContent = t.configFailed;
        } finally {
            if (runBtn) {
                runBtn.disabled = false;
                runBtn.textContent = t.runSkill;
            }
        }
    }

    async function deleteSkill(name) {
        const t = i18n[currentLang];
        if (!name) {
            return;
        }
        if (!confirm(t.delete + ' ' + name + '?')) {
            return;
        }
        try {
            const response = await fetch(API_BASE + '/skills/' + encodeURIComponent(name), {
                method: 'DELETE'
            });
            const data = await response.json();
            if (data.success) {
                loadSkills();
            }
        } catch (e) {
            alert(t.configFailed);
        }
    }

    async function deleteFile(id, name) {
        const t = i18n[currentLang];
        if (!id) {
            return;
        }
        const displayName = name || '';
        if (!confirm(t.delete + (displayName ? ' ' + displayName : '') + '?')) {
            return;
        }
        try {
            const response = await fetch(API_BASE + '/files/' + encodeURIComponent(id), {
                method: 'DELETE'
            });
            const data = await response.json();
            if (data.success) {
                loadUploadedFiles();
            } else {
                alert(data.error || t.configFailed);
            }
        } catch (e) {
            alert(t.configFailed);
        }
    }

    async function toggleSkillEnabled(name) {
        const t = i18n[currentLang];
        if (!name) {
            return;
        }
        const skill = skillCache.find(item => item.name === name);
        if (!skill) {
            return;
        }
        const nextEnabled = skill.enabled === false;
        try {
            const response = await fetch(API_BASE + '/skills', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    name: skill.name,
                    category: skill.category || '',
                    description: skill.description || '',
                    template: skill.template || '',
                    enabled: nextEnabled
                })
            });
            const data = await response.json();
            if (data.success) {
                loadSkills();
            } else {
                alert(data.error || t.configFailed);
            }
        } catch (e) {
            alert(t.configFailed);
        }
    }
    
    function syncModelSelect() {
        if (!modelSelect || !currentModelId) {
            return;
        }
        const options = Array.prototype.slice.call(modelSelect.options);
        if (!options.length) {
            return;
        }
        Promise.all(options.map(opt => {
            const name = opt.value;
            return fetch(API_BASE + '/models/' + encodeURIComponent(name))
                .then(res => res.json())
                .then(data => {
                    if (data && data.model === currentModelId) {
                        return name;
                    }
                    return null;
                })
                .catch(() => null);
        })).then(matches => {
            const found = matches.filter(Boolean)[0];
            if (found) {
                modelSelect.value = found;
            }
        });
    }
    
    /**
     * Save model configuration
     */
    async function saveModelConfig() {
        const t = i18n[currentLang];
        const saveBtn = document.getElementById('save-config-btn');
        
        const name = document.getElementById('config-name').value.trim();
        const model = document.getElementById('config-model').value.trim();
        const apiKeyInput = document.getElementById('config-api-key');
        const apiKey = apiKeyInput ? apiKeyInput.value.trim() : '';
        const baseUrl = document.getElementById('config-base-url').value.trim();
        const proxyHost = document.getElementById('config-proxy-host').value.trim();
        const proxyPort = document.getElementById('config-proxy-port').value;
        
        if (!name || !model) {
            alert(currentLang === 'zh' ? '请填写配置名称和Model ID' : 'Please fill in config name and model ID');
            return;
        }
        
        saveBtn.disabled = true;
        saveBtn.textContent = t.savingConfig;
        
        try {
            const response = await fetch(API_BASE + '/models/save', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    name: name,
                    model: model,
                    apiKey: apiKey,
                    originalName: editingModelOriginalName || null,
                    baseUrl: baseUrl || null,
                    proxyHost: proxyHost || null,
                    proxyPort: proxyPort ? parseInt(proxyPort) : null
                })
            });
            
            const data = await response.json();
            
            if (data.success) {
                alert(t.configSaved);
                // Clear form
                document.getElementById('config-name').value = '';
                document.getElementById('config-model').value = '';
                document.getElementById('config-api-key').value = '';
                document.getElementById('config-api-key').removeAttribute('data-has-stored-key');
                document.getElementById('config-base-url').value = '';
                document.getElementById('config-proxy-host').value = '';
                document.getElementById('config-proxy-port').value = '';
                editingModelOriginalName = '';
                // Reload list
                loadModelList();
            } else {
                alert(t.configFailed + ': ' + (data.error || ''));
            }
        } catch (e) {
            alert(t.configFailed + ': ' + e.message);
        } finally {
            saveBtn.disabled = false;
            saveBtn.textContent = t.saveConfig;
        }
    }

    /**
     * Set preset model configuration
     */
    window.setPreset = function(name, model, baseUrl) {
        document.getElementById('config-name').value = name;
        document.getElementById('config-model').value = model;
        document.getElementById('config-base-url').value = baseUrl;
        const apiKeyInput = document.getElementById('config-api-key');
        apiKeyInput.value = '';
        apiKeyInput.removeAttribute('data-has-stored-key');
        apiKeyInput.placeholder = i18n[currentLang].apiKeyPlaceholder;
        editingModelOriginalName = '';
        if (baseUrlPreset) {
            baseUrlPreset.value = baseUrl;
        }
    };
    
    /**
     * Test model by name
     */
    window.testModelByName = async function(name) {
        const testBtn = document.querySelector('.test-btn[onclick*="' + name + '"]');
        const originalText = testBtn ? testBtn.textContent : '';
        if (testBtn) {
            testBtn.disabled = true;
            testBtn.textContent = currentLang === 'zh' ? '测试中...' : 'Testing...';
        }
        
        try {
            const response = await fetch(API_BASE + '/models/test', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({ name: name })
            });
            const data = await response.json();
            if (data.success) {
                alert(currentLang === 'zh' ? '✓ 配置正确！' : '✓ Config valid!');
            } else {
                alert(currentLang === 'zh' ? '✗ ' + data.message : '✗ ' + data.message);
            }
        } catch (e) {
            alert(currentLang === 'zh' ? '✗ 测试失败' : '✗ Test failed');
        } finally {
            if (testBtn) {
                testBtn.disabled = false;
                testBtn.textContent = originalText;
            }
        }
    };
    
    /**
     * Test model configuration
     */
    window.testModelConfig = async function(model, baseUrl, apiKey, proxyHost, proxyPort) {
        const name = document.getElementById('config-name').value.trim();
        const apiKeyInput = document.getElementById('config-api-key');
        if (!model) model = document.getElementById('config-model').value.trim();
        if (!apiKey) apiKey = document.getElementById('config-api-key').value.trim();
        if (!baseUrl) baseUrl = document.getElementById('config-base-url').value.trim();
        if (!proxyHost) proxyHost = document.getElementById('config-proxy-host').value.trim();
        if (!proxyPort) proxyPort = document.getElementById('config-proxy-port').value;
        const hasStoredKey = !!(apiKeyInput && apiKeyInput.dataset && apiKeyInput.dataset.hasStoredKey === 'true');
        if (!model) {
            alert(currentLang === 'zh' ? '请填写Model ID' : 'Please fill in Model ID');
            return;
        }
        if (!apiKey && !hasStoredKey) {
            alert(currentLang === 'zh' ? '请填写API Key' : 'Please fill in API Key');
            return;
        }
        
        const testBtn = document.getElementById('test-config-btn');
        if (testBtn) {
            testBtn.disabled = true;
            testBtn.textContent = currentLang === 'zh' ? '测试中...' : 'Testing...';
        }
        
        try {
            const response = await fetch(API_BASE + '/models/test', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    name: hasStoredKey ? name : null,
                    model,
                    apiKey,
                    baseUrl: baseUrl || null, 
                    proxyHost: proxyHost || null, 
                    proxyPort: proxyPort ? parseInt(proxyPort) : null
                })
            });
            const data = await response.json();
            if (data.success) {
                alert(currentLang === 'zh' ? '✓ 配置正确！' : '✓ Config valid!');
            } else {
                alert(currentLang === 'zh' ? '✗ ' + data.message : '✗ ' + data.message);
            }
        } catch (e) {
            alert(currentLang === 'zh' ? '✗ 测试失败' : '✗ Test failed');
        } finally {
            if (testBtn) {
                testBtn.disabled = false;
                const t = i18n[currentLang];
                testBtn.textContent = t.testConfig || (currentLang === 'zh' ? '测试模型' : 'Test Model');
            }
        }
    };
    
    /**
     * Edit model
     */
    window.editModelByName = async function(name) {
        try {
            const response = await fetch(API_BASE + '/models/' + encodeURIComponent(name));
            const data = await response.json();
            if (!data.success) {
                alert(currentLang === 'zh' ? '获取配置失败' : 'Failed');
                return;
            }
            showModelForm();
            const t = i18n[currentLang];
            const modelModalTitle = document.querySelector('#model-modal h3');
            if (modelModalTitle) {
                modelModalTitle.textContent = t.editModelTitle || (currentLang === 'zh' ? '修改模型配置' : 'Edit Model Config');
            }
            document.getElementById('config-name').value = data.name || '';
            document.getElementById('config-model').value = data.model || '';
            const apiKeyInput = document.getElementById('config-api-key');
            const hasApiKey = !!data.hasApiKey;
            apiKeyInput.value = '';
            if (hasApiKey) {
                apiKeyInput.dataset.hasStoredKey = 'true';
                apiKeyInput.placeholder = currentLang === 'zh'
                    ? '已保存，如需修改请重新输入'
                    : 'Saved. Enter a new key only if you want to change it';
            } else {
                apiKeyInput.removeAttribute('data-has-stored-key');
                apiKeyInput.placeholder = i18n[currentLang].apiKeyPlaceholder;
            }
            document.getElementById('config-base-url').value = data.baseUrl || '';
            document.getElementById('config-proxy-host').value = data.proxyHost || '';
            document.getElementById('config-proxy-port').value = data.proxyPort || '';
            editingModelOriginalName = data.name || name;
        } catch (e) {
            alert(currentLang === 'zh' ? '获取配置失败' : 'Failed');
        }
    };
    

    

    
    /**
     * Use model
     */

    window.useModel = async function(name) {
        const t = i18n[currentLang];
        
        try {
            const response = await fetch(API_BASE + '/models/switch', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ name: name })
            });
            
            const data = await response.json();
            
            if (data.success) {
                alert(t.modelSwitched + ': ' + name);
                loadConfig();
            } else {
                alert(data.error || (currentLang === 'zh' ? '切换失败' : 'Switch failed'));
            }
        } catch (e) {
            alert(currentLang === 'zh' ? '切换失败' : 'Switch failed');
        }
    };
    
    /**
     * Delete model
     */
    window.deleteModel = async function(name) {
        const t = i18n[currentLang];
        
        if (!confirm(t.confirmDelete)) {
            return;
        }
        
        try {
            const response = await fetch(API_BASE + '/models/' + encodeURIComponent(name), {
                method: 'DELETE'
            });
            
            const data = await response.json();
            
            if (data.success) {
                alert(t.modelDeleted);
                loadModelList();
            } else {
                alert(data.error || (currentLang === 'zh' ? '删除失败' : 'Delete failed'));
            }
        } catch (e) {
            alert(currentLang === 'zh' ? '删除失败' : 'Delete failed');
        }
    };

    window.editSkillByName = function(name) {
        editSkillByName(name);
    };

    window.deleteSkill = function(name) {
        deleteSkill(name);
    };
    
    /**
     * Load logs
     */
    function formatNumber(num) {
        if (num >= 1000000) {
            return (num / 1000000).toFixed(1) + 'M';
        } else if (num >= 1000) {
            return (num / 1000).toFixed(1) + 'K';
        }
        return num.toString();
    }

    async function loadLogs() {
        const logsContainer = logsContentEl;
        const t = i18n[currentLang];
        
        if (!logsContainer || !logsGutterInnerEl) {
            console.error('loadLogs: logs elements not found');
            return;
        }

        logsContainer.textContent = t.loadingLogs;
        logsGutterInnerEl.textContent = '1';
        
        try {
            const response = await fetch(API_BASE + '/logs?lines=2000');
            
            if (!response.ok) {
                throw new Error('HTTP ' + response.status);
            }
            const data = await response.json();
            
            let logContent = '';
            if (data && data.success) {
                logContent = data.logs || '';
                if (!logContent.trim()) {
                    logContent = currentLang === 'zh' ? '暂无日志' : 'No logs';
                }
            } else {
                let errorMsg = currentLang === 'zh' ? '加载失败' : 'Failed to load';
                if (data && data.error) {
                    errorMsg += ': ' + data.error;
                }
                if (data && data.workDir) {
                    errorMsg += '\nWorkDir: ' + data.workDir;
                }
                if (data && data.triedPaths) {
                    errorMsg += '\nTried: ' + data.triedPaths;
                }
                console.error('Logs load failed:', errorMsg);
                logContent = errorMsg;
            }
            let normalized = logContent.replace(/\r\n/g, '\n').replace(/\r/g, '\n');
            if (normalized.endsWith('\n')) {
                normalized = normalized.slice(0, -1);
            }
            const lines = normalized.length ? normalized.split('\n') : [''];
            const count = lines.length;
            const nums = [];
            for (let i = 1; i <= count; i++) {
                nums.push(i.toString());
            }
            logsContainer.textContent = normalized;
            logsGutterInnerEl.textContent = nums.join('\n');
            logsContainer.scrollTop = logsContainer.scrollHeight;
            requestAnimationFrame(function() {
                const contentHeight = logsContainer.scrollHeight;
                if (logsGutterInnerEl.scrollHeight < contentHeight) {
                    logsGutterInnerEl.style.minHeight = contentHeight + 'px';
                } else {
                    logsGutterInnerEl.style.minHeight = '';
                }
                logsGutterInnerEl.style.transform = 'translateY(' + (-logsContainer.scrollTop) + 'px)';
            });
        } catch (e) {
            console.error('loadLogs error:', e);
            logsContainer.textContent = currentLang === 'zh' ? '加载失败: ' + e.message : 'Failed to load: ' + e.message;
            logsGutterInnerEl.textContent = '1';
        }
    }
    
    async function refreshThinkingLogs() {
        const t = i18n[currentLang];
        if (refreshThinkingBtnEl) {
            refreshThinkingBtnEl.disabled = true;
            refreshThinkingBtnEl.textContent = '⏳';
        }
        try {
            const response = await fetch(API_BASE + '/logs?lines=200');
            if (!response.ok) {
                throw new Error('HTTP ' + response.status);
            }
            const data = await response.json();
            if (data && data.success) {
                const title = t.thinkingLogsTitle || (currentLang === 'zh' ? '思考日志' : 'Thinking Logs');
                let content = (data.logs || '').replace(/\r\n/g, '\n').replace(/\r/g, '\n');
                if (!content.trim()) {
                    return;
                }
                content = content.split('\n')
                    .filter(line => line.indexOf('[API] API_CALL') === -1)
                    .map(line => line.replace(/^\[\d{4}-\d{2}-\d{2}[^\]]*\]\s*/, ''))
                    .map(line => line.replace(/^\s+/, ''))
                    .filter(line => !isExitCodeLine(line))
                    .filter(line => line.trim().length > 0)
                    .join('\n');
                if (!content.trim()) {
                    return;
                }
                const existing = chatContainer ? chatContainer.querySelectorAll('.message.thinking-log') : [];
                if (existing && existing.length) {
                    existing.forEach(el => el.remove());
                }
                if (lastThinkingLogContent && content.startsWith(lastThinkingLogContent)) {
                    let delta = content.slice(lastThinkingLogContent.length);
                    delta = delta.replace(/^\n+/, '');
                    if (!delta.trim()) {
                        lastThinkingLogContent = content;
                        return;
                    }
                    addMessage('thinking-log', title + '\n' + delta, false);
                } else {
                    addMessage('thinking-log', title + '\n' + content.trim(), false);
                }
                lastThinkingLogContent = content;
            } else {
                const errorText = (data && data.error) ? data.error : (currentLang === 'zh' ? '加载失败' : 'Failed to load');
                addMessage('error', errorText);
            }
        } catch (e) {
            addMessage('error', currentLang === 'zh' ? ('加载失败: ' + e.message) : ('Failed to load: ' + e.message));
        } finally {
            if (refreshThinkingBtnEl) {
                refreshThinkingBtnEl.disabled = false;
                refreshThinkingBtnEl.textContent = '⟳';
                const title = t.refreshThinking || (currentLang === 'zh' ? '刷新' : 'Refresh');
                refreshThinkingBtnEl.title = title;
                refreshThinkingBtnEl.setAttribute('aria-label', title);
            }
        }
    }
    
    /**
     * Load tokens
     */
    async function loadTokens() {
        const t = i18n[currentLang];
        
        const totalInputEl = document.getElementById('total-input');
        if (!totalInputEl) {
            console.error('loadTokens: total-input element not found');
            return;
        }

        document.getElementById('total-input').textContent = t.loadingTokens;
        document.getElementById('total-output').textContent = t.loadingTokens;
        document.getElementById('total-tokens').textContent = t.loadingTokens;
        document.getElementById('total-cost').textContent = '$0';
        document.getElementById('token-detail-content').textContent = t.loadingTokens;
        if (tokenPricingEl) {
            tokenPricingEl.textContent = getDefaultPricingList();
        }
        
        try {
            const response = await fetch(API_BASE + '/tokens');
            if (!response.ok) {
                throw new Error('HTTP ' + response.status);
            }
            const data = await response.json();
            
            if (data.success) {
                document.getElementById('total-input').textContent = formatNumber(data.totalInputTokens || 0);
                document.getElementById('total-output').textContent = formatNumber(data.totalOutputTokens || 0);
                document.getElementById('total-tokens').textContent = formatNumber(data.totalTokens || 0);
                document.getElementById('total-cost').textContent = '$' + (data.totalCost || 0).toFixed(4);
                document.getElementById('token-detail-content').textContent = data.content || (currentLang === 'zh' ? '暂无详情' : 'No details');
                if (tokenPricingEl) {
                    tokenPricingEl.textContent = getDefaultPricingList();
                }
            } else {
                // Add else branch to show error
                document.getElementById('token-detail-content').textContent = currentLang === 'zh' ? '加载失败' : 'Failed to load';
            }
        } catch (e) {
            document.getElementById('total-input').textContent = '0';
            document.getElementById('total-output').textContent = '0';
            document.getElementById('total-tokens').textContent = '0';
            document.getElementById('total-cost').textContent = '$0';
            document.getElementById('token-detail-content').textContent = currentLang === 'zh' ? '加载失败: ' + e.message : 'Failed to load: ' + e.message;
            if (tokenPricingEl) {
                tokenPricingEl.textContent = getDefaultPricingList();
            }
    }
    
}

    function showSkillForm() {
        if (skillModalTitleEl) {
            skillModalTitleEl.textContent = '自定义技能';
        }
        if (skillFormSectionEl) {
            skillFormSectionEl.style.display = 'block';
        }
        if (skillTestSectionEl) {
            skillTestSectionEl.style.display = 'none';
        }
        if (skillModalEl) {
            skillModalEl.style.display = 'block';
        }
    }

    function showSkillTest() {
        if (skillModalTitleEl) {
            skillModalTitleEl.textContent = '技能测试';
        }
        if (skillTestSectionEl) {
            skillTestSectionEl.style.display = 'block';
        }
        if (skillFormSectionEl) {
            skillFormSectionEl.style.display = 'none';
        }
        if (skillModalEl) {
            skillModalEl.style.display = 'block';
        }
    }

    function showModelForm() {
        const t = i18n[currentLang];
        const modelModalTitle = document.querySelector('#model-modal h3');
        if (modelModalTitle) {
            modelModalTitle.textContent = t.addNewModel;
        }
        const nameInput = document.getElementById('config-name');
        const modelInput = document.getElementById('config-model');
        const apiKeyInput = document.getElementById('config-api-key');
        const baseUrlInput = document.getElementById('config-base-url');
        const proxyHostInput = document.getElementById('config-proxy-host');
        const proxyPortInput = document.getElementById('config-proxy-port');
        if (nameInput) nameInput.value = '';
        if (modelInput) modelInput.value = '';
        if (apiKeyInput) {
            apiKeyInput.value = '';
            apiKeyInput.removeAttribute('data-has-stored-key');
            apiKeyInput.placeholder = t.apiKeyPlaceholder;
        }
        if (baseUrlInput) baseUrlInput.value = '';
        if (proxyHostInput) proxyHostInput.value = '';
        if (proxyPortInput) proxyPortInput.value = '';
        editingModelOriginalName = '';
        if (modelCreateSectionEl) {
            modelCreateSectionEl.style.display = 'block';
        }
        if (modelModalEl) {
            modelModalEl.style.display = 'block';
        }
    }

    function closeSkillModal() {
        if (skillModalEl) {
            skillModalEl.style.display = 'none';
        }
        if (skillFormSectionEl) {
            skillFormSectionEl.style.display = 'none';
        }
        if (skillTestSectionEl) {
            skillTestSectionEl.style.display = 'none';
        }
    }

    function closeModelModal() {
        if (modelModalEl) {
            modelModalEl.style.display = 'none';
        }
    }

    function getDefaultPricingList() {
        return [
            'Claude Sonnet 4: $3 / $15 (输入/输出，USD / 1M tokens)',
            'Claude Haiku 3.5: $1 / $5 (输入/输出，USD / 1M tokens)',
            'OpenAI GPT-4o: $5 / $15 (输入/输出，USD / 1M tokens)',
            'OpenAI GPT-4o-mini: $0.15 / $0.6 (输入/输出，USD / 1M tokens)',
            'DeepSeek-Chat: $0.27 / $1.10 (输入/输出，USD / 1M tokens)',
            'DeepSeek-Reasoner: $0.55 / $2.19 (输入/输出，USD / 1M tokens)',
            'Qwen3.5-Plus: 参考阿里云定价',
            'GLM-4: 参考智谱官方定价'
        ].join('\n');
    }
    
    /**
     * Send message
     */
    async function sendMessage() {
        if (!userInput) return;
        if (!sendBtn) return;
        const message = userInput.value.trim();
        const selectedFileIds = chatFileSelectEl ? Array.from(chatFileSelectEl.selectedOptions || []).map(option => decodeURIComponent(option.value)).filter(Boolean) : [];
        const selectedFileIdSet = new Set(selectedFileIds);
        const selectedFileInfos = uploadedFiles.filter(file => selectedFileIdSet.has(file.id)).map(file => {
            return {
                id: file.id || '',
                name: file.originalName || file.name || '',
                size: file.size || 0,
                category: file.category || '',
                timeKey: file.timeKey || ''
            };
        });
        const totalSelectedSize = selectedFileInfos.reduce(function(sum, item) {
            return sum + (item.size || 0);
        }, 0);
        if (!message || isLoading) return;
        
        // Add user message to chat
        const currentSession = getCurrentSession();
        if (currentSession && (!currentSession.messages || !currentSession.messages.length) && chatContainer) {
            chatContainer.innerHTML = '';
        }
        addMessage('user', message);
        if (chatContainer) {
            const existing = chatContainer.querySelectorAll('.message.thinking-log');
            if (existing && existing.length) {
                existing.forEach(el => el.remove());
            }
        }
        lastThinkingLogContent = '';
        
        // Clear input
        userInput.value = '';
        
        // Show loading
        const t = i18n[currentLang];
        isLoading = true;
        sendBtn.disabled = true;
        sendBtn.innerHTML = '<span class="loading"></span>' + t.loading;
        const thinkingEl = addTransientMessage('system', uiThinkingMessage || t.loading);
        
        try {
            const response = await fetch(API_BASE + '/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    message: message,
                    sessionId: sessionId,
                    fileIds: selectedFileIds,
                    fileInfos: selectedFileInfos,
                    fileTotalSize: totalSelectedSize
                })
            });
            if (!response.ok) {
                const raw = await response.text();
                let data = null;
                try {
                    data = JSON.parse(raw);
                } catch (e) {
                    data = null;
                }
                const errorText = data && (data.error || data.message) ? (data.error || data.message) : raw || ('HTTP ' + response.status);
                addMessage('error', formatChatError(errorText));
                return;
            }
            const data = await response.json();
            
            if (data.success) {
                sessionId = data.sessionId;
                const currentSession = getCurrentSession();
                if (currentSession && currentSession.sessionId !== sessionId) {
                    currentSession.sessionId = sessionId;
                    saveSessions();
                }
                if (chatFileSelectEl) {
                    Array.from(chatFileSelectEl.options || []).forEach(option => {
                        option.selected = false;
                    });
                }
                if (chatFilePreviewEl) {
                    chatFilePreviewEl.classList.add('hidden');
                }
                if (chatFilePreviewListEl) {
                    chatFilePreviewListEl.innerHTML = '';
                }
                const parsedTool = extractToolOutput(data.message || '');
                if (parsedTool.toolOutput) {
                    const blocks = parseToolOutputBlocks(parsedTool.toolOutput);
                    addCommandBlocks(blocks, parsedTool.toolOutput);
                }
                const parsedThought = extractThought(parsedTool.message);
                if (parsedThought.thought) {
                    addMessage('thought', parsedThought.thought);
                }
                if (data.skillNames && data.skillNames.length) {
                    addMessage('system', t.skillUsed + data.skillNames.join(', '));
                }
                addMessage('assistant', parsedThought.message);
            } else {
                addMessage('error', formatChatError(data.error || t.unknownError));
            }
        } catch (e) {
            addMessage('error', t.connectionFailed + e.message);
        } finally {
            isLoading = false;
            sendBtn.disabled = false;
            sendBtn.textContent = t.send;
            chatContainer.scrollTop = chatContainer.scrollHeight;
            if (thinkingEl && thinkingEl.parentNode) {
                thinkingEl.parentNode.removeChild(thinkingEl);
            }
        }
    }

    function formatChatError(message) {
        const msg = message || '';
        const lower = msg.toLowerCase();
        if (lower.indexOf('maximum context length') > -1 || lower.indexOf('context length') > -1 || lower.indexOf('too long') > -1) {
            if (currentLang === 'zh') {
                return '上下文长度超限，建议减少选择文件数量或缩短文件内容。\n' + msg;
            }
            return 'Context length exceeded. Reduce selected files or shorten content.\n' + msg;
        }
        return msg;
    }

    async function handlePastedImages(files) {
        if (!files || !files.length) {
            return;
        }
        for (let i = 0; i < files.length; i++) {
            const file = normalizePastedFile(files[i], i);
            await uploadFile(file);
            toggleChatFileSelect(true);
        }
    }

    async function handlePastedFiles(files) {
        if (!files || !files.length) {
            return;
        }
        for (let i = 0; i < files.length; i++) {
            const file = normalizePastedFile(files[i], i);
            await uploadFile(file);
            toggleChatFileSelect(true);
        }
    }

    function normalizePastedFile(file, index) {
        if (!file) {
            return file;
        }
        const name = buildPastedFileName(file, index);
        try {
            return new File([file], name, { type: file.type || 'application/octet-stream' });
        } catch (e) {
            return file;
        }
    }

    function buildPastedFileName(file, index) {
        const now = new Date();
        const pad = function(value) {
            return value.toString().padStart(2, '0');
        };
        const stamp = now.getFullYear().toString() +
            pad(now.getMonth() + 1) +
            pad(now.getDate()) + '_' +
            pad(now.getHours()) +
            pad(now.getMinutes()) +
            pad(now.getSeconds());
        let ext = 'png';
        if (file && file.type && file.type.indexOf('/') > -1) {
            ext = file.type.split('/')[1] || ext;
        }
        ext = ext.replace(/[^a-zA-Z0-9]/g, '') || 'png';
        return 'pasted_' + stamp + '_' + (index + 1) + '.' + ext;
    }
    
    /**
     * Add message to chat
     */
    function addMessage(type, content, persist, variant) {
        if (!chatContainer) {
            console.error('chatContainer is null in addMessage');
            return;
        }
        if (!content) content = '';
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message ' + type;
        if (variant) {
            messageDiv.classList.add(variant);
        }
        
        if (type === 'thought' || type === 'thinking-log') {
            const header = document.createElement('div');
            const body = document.createElement('div');
            header.className = 'thought-header';
            body.className = 'thought-body collapsed';
            const isThinkingLog = type === 'thinking-log';
            header.textContent = isThinkingLog
                ? (currentLang === 'zh' ? '思考日志（展开）' : 'Thinking Logs (show)')
                : (currentLang === 'zh' ? '思考过程（展开）' : 'Thoughts (show)');
            body.textContent = content;
            header.addEventListener('click', function() {
                const expanded = body.classList.contains('collapsed');
                if (expanded) {
                    body.classList.remove('collapsed');
                    header.textContent = isThinkingLog
                        ? (currentLang === 'zh' ? '思考日志（收起）' : 'Thinking Logs (hide)')
                        : (currentLang === 'zh' ? '思考过程（收起）' : 'Thoughts (hide)');
                } else {
                    body.classList.add('collapsed');
                    header.textContent = isThinkingLog
                        ? (currentLang === 'zh' ? '思考日志（展开）' : 'Thinking Logs (show)')
                        : (currentLang === 'zh' ? '思考过程（展开）' : 'Thoughts (show)');
                }
            });
            messageDiv.appendChild(header);
            messageDiv.appendChild(body);
        } else if (content.includes('Tool calls requested:')) {
            messageDiv.innerHTML = formatToolCalls(content);
        } else {
            messageDiv.textContent = content;
        }
        
        chatContainer.appendChild(messageDiv);
        chatContainer.scrollTop = chatContainer.scrollHeight;
        if (persist !== false) {
            appendToSession(type, content);
        }
    }

    function addTransientMessage(type, content) {
        if (!chatContainer) {
            return null;
        }
        if (!content) content = '';
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message ' + type;
        messageDiv.textContent = content;
        chatContainer.appendChild(messageDiv);
        chatContainer.scrollTop = chatContainer.scrollHeight;
        return messageDiv;
    }

    function isExitCodeLine(line) {
        const value = (line || '').trim();
        return /^(?:\[?\s*(?:Exit code|退出码)[:：]\s*-?\d+\s*\]?)$/i.test(value);
    }

    function stripExitCodeLines(text) {
        if (!text) {
            return '';
        }
        return text
            .split(/\r?\n/)
            .filter(line => !isExitCodeLine(line))
            .join('\n')
            .trim();
    }

    function extractThought(content) {
        let thought = '';
        let message = content;
        const thinkingMatch = content.match(/<thinking>([\s\S]*?)<\/thinking>/i);
        if (thinkingMatch) {
            thought = stripExitCodeLines(thinkingMatch[1].trim());
            message = content.replace(thinkingMatch[0], '').trim();
            return { thought, message };
        }
        const splitMatch = content.match(/^(?:思考|Thinking|Thoughts?)[:：]\s*([\s\S]*?)(?:\n{2,}|\n(?=\S)|$)/i);
        if (splitMatch) {
            thought = stripExitCodeLines(splitMatch[1].trim());
            message = content.replace(splitMatch[0], '').trim();
        }
        return { thought, message };
    }

    function extractToolOutput(content) {
        let toolOutput = '';
        let message = content;
        const match = content.match(/<tool_output>([\s\S]*?)<\/tool_output>/i);
        if (match) {
            toolOutput = match[1].trim();
            message = content.replace(match[0], '').trim();
        }
        return { toolOutput, message };
    }

    function parseToolOutputBlocks(toolOutput) {
        const lines = toolOutput.split(/\r?\n/);
        const rawBlocks = [];
        let current = [];
        for (let i = 0; i < lines.length; i++) {
            const line = lines[i];
            if (/^\[.+\]$/.test(line.trim()) && current.length > 0) {
                rawBlocks.push(current);
                current = [line];
            } else {
                current.push(line);
            }
        }
        if (current.length) {
            rawBlocks.push(current);
        }
        return rawBlocks.map(blockLines => {
            let tool = '';
            let command = '';
            let output = '';
            let outputIndex = -1;
            if (blockLines.length && /^\[.+\]$/.test(blockLines[0].trim())) {
                tool = blockLines[0].trim().slice(1, -1);
            }
            for (let i = 0; i < blockLines.length; i++) {
                const line = blockLines[i];
                const commandMatch = line.match(/^(命令|Command)[:：]\s*(.*)$/i);
                if (commandMatch) {
                    command = commandMatch[2].trim();
                    continue;
                }
                if (/^(输出|Output)[:：]/i.test(line)) {
                    outputIndex = i + 1;
                    break;
                }
            }
            if (outputIndex >= 0) {
                output = stripExitCodeLines(blockLines.slice(outputIndex).join('\n').trim());
            }
            return { tool, command, output };
        });
    }

    function addCommandBlocks(blocks, toolOutput, persist) {
        if (!chatContainer) {
            console.error('chatContainer is null in addCommandBlocks');
            return;
        }
        const t = i18n[currentLang];
        const messageDiv = document.createElement('div');
        messageDiv.className = 'message command';
        blocks.forEach(block => {
            const blockDiv = document.createElement('div');
            blockDiv.className = 'command-block';
            const header = document.createElement('div');
            header.className = 'command-header';
            const meta = document.createElement('div');
            meta.className = 'command-meta';
            const title = document.createElement('div');
            title.className = 'command-title';
            title.textContent = block.tool || t.commandLabel;
            meta.appendChild(title);
            if (block.command) {
                const cmd = document.createElement('div');
                cmd.className = 'command-line';
                cmd.textContent = block.command;
                meta.appendChild(cmd);
            }
            header.appendChild(meta);
            let outputEl = null;
            let toggleBtn = null;
            if (block.output && !commandOnly) {
                toggleBtn = document.createElement('button');
                toggleBtn.className = 'command-toggle';
                toggleBtn.type = 'button';
                toggleBtn.textContent = commandCollapse ? t.expand : t.collapse;
                header.appendChild(toggleBtn);
                outputEl = document.createElement('div');
                outputEl.className = 'command-output';
                if (commandCollapse) {
                    outputEl.classList.add('collapsed');
                }
                outputEl.textContent = block.output;
                toggleBtn.addEventListener('click', function() {
                    const collapsed = outputEl.classList.toggle('collapsed');
                    toggleBtn.textContent = collapsed ? t.expand : t.collapse;
                });
            }
            blockDiv.appendChild(header);
            if (outputEl) {
                blockDiv.appendChild(outputEl);
            }
            messageDiv.appendChild(blockDiv);
        });
        chatContainer.appendChild(messageDiv);
        chatContainer.scrollTop = chatContainer.scrollHeight;
        if (persist !== false && toolOutput) {
            appendToSession('command', toolOutput);
        }
    }
    
    /**
     * Format tool calls for display
     */
    function formatToolCalls(content) {
        let html = escapeHtml(content);
        html = html.replace(/\n/g, '<br>');
        html = html.replace(/- (.+?):/g, '<br><div class="tool-call">$1:</div>');
        return html;
    }
    
    /**
     * Escape HTML
     */
    function escapeHtml(text) {
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    window.sendMessage = sendMessage;
}());
