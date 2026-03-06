<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Java Claude 智能代理</title>
    <style>
        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }
        
        :root {
            --bg: #f7f8fa;
            --surface: #ffffff;
            --surface-2: #f2f4f7;
            --surface-3: #eef1f5;
            --border: #e5e7eb;
            --text: #0f172a;
            --muted: #64748b;
            --accent: #2563eb;
            --accent-strong: #1d4ed8;
            --danger: #ef4444;
            --button-text: #ffffff;
            --shadow-sm: 0 1px 2px rgba(16, 24, 40, 0.06);
            --shadow-md: 0 6px 16px rgba(16, 24, 40, 0.08);
            --shadow-lg: 0 16px 40px rgba(16, 24, 40, 0.12);
        }
        
        body.theme-light {
            --bg: #f7f8fa;
            --surface: #ffffff;
            --surface-2: #f2f4f7;
            --surface-3: #eef1f5;
            --border: #e5e7eb;
            --text: #0f172a;
            --muted: #64748b;
            --accent: #2563eb;
            --accent-strong: #1d4ed8;
            --danger: #ef4444;
            --button-text: #ffffff;
            --shadow-sm: 0 1px 2px rgba(16, 24, 40, 0.06);
            --shadow-md: 0 6px 16px rgba(16, 24, 40, 0.08);
            --shadow-lg: 0 16px 40px rgba(16, 24, 40, 0.12);
        }
        
        body.theme-dark {
            --bg: #0b0f1a;
            --surface: #111827;
            --surface-2: #0f172a;
            --surface-3: #0b1220;
            --border: #1f2937;
            --text: #e5e7eb;
            --muted: #94a3b8;
            --accent: #3b82f6;
            --accent-strong: #2563eb;
            --danger: #f87171;
            --button-text: #ffffff;
            --shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.4);
            --shadow-md: 0 8px 20px rgba(0, 0, 0, 0.45);
            --shadow-lg: 0 18px 40px rgba(0, 0, 0, 0.5);
        }
        
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
            background: var(--bg);
            color: var(--text);
            min-height: 100vh;
            height: 100vh;
            display: flex;
            flex-direction: column;
        }
        
        header {
            background-color: var(--surface);
            padding: 16px 24px;
            border-bottom: 1px solid var(--border);
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: var(--shadow-sm);
        }
        
        .header-left {
            display: flex;
            align-items: center;
            gap: 20px;
        }
        
        .tab-session-wrap {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        
        .session-menu-panel {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 12px;
            padding: 10px;
            display: flex;
            flex-direction: column;
            gap: 8px;
            box-shadow: var(--shadow-sm);
        }
        
        .sidebar.collapsed .session-menu-panel {
            display: none;
        }
        
        .sidebar.collapsed .tab-session-wrap {
            gap: 0;
        }
        
        h1 {
            font-size: 1.05rem;
            font-weight: 600;
            color: var(--accent);
            letter-spacing: 0.2px;
        }
        
        .header-right {
            display: flex;
            align-items: center;
            gap: 15px;
        }
        
        .config-info {
            font-size: 0.8rem;
            color: var(--muted);
            max-width: 200px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            flex-shrink: 1;
            font-weight: 500;
        }
        
        .control-select {
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--text);
            padding: 9px 12px;
            border-radius: 10px;
            cursor: pointer;
            font-size: 0.85rem;
            font-weight: 500;
            font-family: inherit;
            flex-shrink: 0;
            height: 40px;
            line-height: 22px;
        }

        .control-input {
            width: 100%;
            padding: 9px 12px;
            border: 1px solid var(--border);
            border-radius: 10px;
            background-color: var(--surface);
            color: var(--text);
            font-size: 0.85rem;
            font-weight: 500;
            font-family: inherit;
            height: 40px;
            line-height: 22px;
        }
        
        .app-shell {
            flex: 1;
            min-height: 0;
            display: flex;
            flex-direction: row;
            gap: 14px;
            padding: 16px;
        }
        
        .sidebar {
            width: 196px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 16px;
            padding: 14px;
            display: flex;
            flex-direction: column;
            gap: 12px;
            transition: width 0.2s ease;
            box-shadow: var(--shadow-sm);
        }
        
        .sidebar.collapsed {
            width: 68px;
            padding: 12px;
        }
        
        .sidebar-toggle {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 100%;
            height: 36px;
            border-radius: 12px;
            border: 1px solid var(--border);
            background: var(--surface-3);
            color: var(--muted);
            cursor: pointer;
            font-size: 1rem;
            margin-top: auto;
            font-family: inherit;
            font-weight: 500;
        }
        
        .sidebar.collapsed .tab-btn span:not(.tab-icon) {
            display: none;
        }
        
        .tab-nav {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        
        .session-new-btn {
            background: transparent;
            color: var(--accent);
            border: 1px solid var(--border);
            border-radius: 10px;
            padding: 4px 10px;
            cursor: pointer;
            font-size: 0.85rem;
        }
        
        .tab-label {
            flex: 1;
        }
        
        .tab-new-icon {
            width: 24px;
            height: 24px;
            border-radius: 6px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-size: 0.85rem;
            color: var(--button-text);
            background: var(--accent);
            border: 1px solid var(--accent-strong);
        }
        
        .tab-btn:hover .tab-new-icon {
            color: #ffffff;
            border-color: #10a37f;
        }
        
        .sidebar.collapsed .tab-new-icon {
            margin-left: 0;
        }
        
        .tab-btn {
            padding: 10px 14px;
            background: var(--surface);
            border: 1px solid var(--border);
            color: var(--muted);
            cursor: pointer;
            font-size: 0.9rem;
            font-weight: 500;
            font-family: inherit;
            border-radius: 12px;
            text-align: left;
            transition: all 0.2s ease;
            display: flex;
            align-items: center;
            gap: 8px;
        }
        
        .tab-icon {
            width: 20px;
            height: 20px;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-size: 0.9rem;
        }
        
        .sidebar.collapsed .tab-btn {
            justify-content: center;
            padding: 10px;
        }
        
        .tab-btn:hover {
            color: var(--text);
            background: var(--surface-2);
            border-color: var(--border);
        }
        
        .tab-btn.active {
            color: var(--button-text);
            background: var(--accent);
            border-color: var(--accent-strong);
            box-shadow: 0 6px 16px rgba(37, 99, 235, 0.2);
        }
        
        .tab-panel {
            flex: 1;
            min-height: 0;
            display: flex;
            flex-direction: column;
            overflow: hidden;
        }
        
        .tab-content {
            display: none;
            flex: 1;
            min-height: 0;
            flex-direction: column;
            overflow: hidden;
        }
        
        .tab-content.active {
            display: flex;
            flex-direction: column;
            flex: 1;
            min-height: 0;
        }
        
        .panel {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 18px;
            padding: 16px;
            display: flex;
            flex-direction: column;
            gap: 12px;
            min-height: 0;
            box-shadow: var(--shadow-sm);
        }
        
        .panel-title {
            font-size: 0.95rem;
            color: var(--muted);
            font-weight: 600;
            letter-spacing: 0.2px;
        }
        
        .chat-layout {
            display: flex;
            flex-direction: column;
            gap: 12px;
            flex: 1;
            min-height: 0;
        }
        
        .session-panel {
            background-color: var(--surface);
            border: 1px solid var(--border);
            border-radius: 14px;
            padding: 10px 12px;
            display: flex;
            flex-direction: column;
            gap: 10px;
            box-shadow: var(--shadow-sm);
        }
        
        
        
        .session-list {
            display: flex;
            flex-direction: column;
            gap: 6px;
            max-height: 240px;
            overflow: auto;
        }
        
        .session-item {
            background-color: var(--surface-2);
            border: 1px solid transparent;
            border-radius: 10px;
            padding: 8px 10px;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 10px;
            color: var(--text);
        }
        
        .session-item.active {
            border-color: var(--accent);
            box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.15);
        }
        
        .session-item-main {
            display: flex;
            flex-direction: column;
            gap: 2px;
            min-width: 0;
            flex: 1;
        }
        
        .session-item-title {
            font-size: 0.88rem;
            font-weight: 600;
            color: var(--text);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        
        .session-item-meta {
            font-size: 0.75rem;
            color: var(--muted);
        }
        
        .session-item-delete {
            background: transparent;
            border: 1px solid var(--border);
            color: var(--muted);
            border-radius: 8px;
            width: 22px;
            height: 22px;
            padding: 0;
            cursor: pointer;
            font-size: 0.85rem;
            line-height: 1;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            white-space: nowrap;
        }
        
        .session-item-delete:hover {
            color: var(--text);
            border-color: var(--accent);
        }
        
        #chat-container {
            flex: 1;
            overflow-y: auto;
            padding: 20px;
            display: flex;
            flex-direction: column;
            gap: 15px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 14px;
            box-shadow: var(--shadow-sm);
        }
        
        .message {
            max-width: 80%;
            padding: 12px 16px;
            border-radius: 8px;
            white-space: pre-wrap;
            word-wrap: break-word;
            line-height: 1.5;
        }
        
        .message.user {
            align-self: flex-end;
            background-color: var(--accent);
            color: var(--button-text);
        }
        
        .message.assistant {
            align-self: flex-start;
            background-color: var(--surface);
            border: 1px solid var(--border);
        }
        
        .message.error {
            align-self: flex-start;
            background-color: #2a1414;
            border: 1px solid #3f1e1e;
            color: #fca5a5;
        }
        
        .message.system {
            align-self: flex-start;
            background-color: var(--surface-2);
            border: 1px solid var(--border);
            font-size: 0.9rem;
            color: var(--muted);
            text-align: left;
        }

        .message.welcome {
            align-self: center;
            text-align: center;
        }
        
        .input-container {
            background-color: var(--surface);
            padding: 12px;
            border: 1px solid var(--border);
            display: flex;
            gap: 10px;
            flex-shrink: 0;
            border-radius: 14px;
            flex-direction: column;
            box-shadow: var(--shadow-sm);
        }
        
        .input-row {
            display: flex;
            gap: 10px;
            align-items: center;
        }

        .input-row .control-select {
            flex: 1;
            min-width: 0;
        }

        #skill-upload-btn {
            flex: 0 0 96px;
            width: 96px;
            white-space: nowrap;
        }

        .upload-btn {
            background: var(--accent);
            color: var(--button-text);
            border: none;
            padding: 8px 14px;
            border-radius: 10px;
            font-size: 0.85rem;
            font-weight: 500;
            font-family: inherit;
            cursor: pointer;
            box-shadow: var(--shadow-sm);
        }

        .upload-btn:hover {
            background-color: var(--accent-strong);
        }

        .attachment-list {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }

        .attachment-item {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 10px;
            padding: 6px 10px;
            font-size: 0.8rem;
            color: var(--text);
        }

        .attachment-link {
            color: var(--accent);
            text-decoration: none;
        }

        .attachment-link:hover {
            text-decoration: underline;
        }

        .chat-file-select {
            min-width: 140px;
            max-width: 220px;
            max-height: 140px;
            font-size: 0.75rem;
            height: 140px;
        }

        .chat-file-select.hidden {
            display: none;
        }

        .chat-file-preview {
            position: relative;
            display: flex;
            flex-direction: column;
            gap: 8px;
            margin-bottom: 8px;
        }

        .chat-file-preview.hidden {
            display: none;
        }

        .chat-file-preview-list {
            display: flex;
            flex-wrap: wrap;
            gap: 10px;
        }

        .chat-file-chip {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 6px 8px;
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 8px;
            color: var(--text);
            max-width: 280px;
        }

        .chat-file-chip-name {
            font-size: 0.8rem;
            color: var(--text);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }

        .chat-file-chip-remove {
            width: 22px;
            height: 22px;
            border-radius: 6px;
            border: 1px solid var(--border);
            background: var(--surface);
            color: var(--muted);
            cursor: pointer;
            line-height: 18px;
        }

        .chat-file-chip-remove:hover {
            color: var(--text);
            border-color: var(--accent);
        }

        .chat-image-item {
            display: flex;
            align-items: center;
            gap: 8px;
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 8px;
            padding: 6px 8px;
            max-width: 280px;
            position: relative;
        }

        .chat-image-link {
            display: inline-flex;
            align-items: center;
        }

        .chat-image-thumb {
            width: 72px;
            height: 72px;
            border-radius: 6px;
            object-fit: cover;
            border: 1px solid var(--border);
        }

        .chat-image-hover {
            position: absolute;
            bottom: 100%;
            left: 0;
            margin-bottom: 6px;
            width: 240px;
            height: 240px;
            object-fit: contain;
            background: var(--surface-1);
            border: 1px solid var(--border);
            border-radius: 8px;
            padding: 6px;
            display: none;
            z-index: 10;
        }

        .chat-image-item:hover .chat-image-hover {
            display: block;
        }

        .chat-image-meta {
            display: flex;
            flex-direction: column;
            gap: 2px;
            font-size: 0.75rem;
            color: var(--muted);
            max-width: 160px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }

        .chat-image-type {
            font-weight: 600;
            color: var(--text);
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }

        .chat-preview-close {
            align-self: flex-end;
            background: var(--surface-2);
            border: 1px solid var(--border);
            color: var(--text);
            border-radius: 8px;
            width: 28px;
            height: 28px;
            line-height: 26px;
            cursor: pointer;
        }

        .chat-preview-close.hidden {
            display: none;
        }


        .skill-group-title {
            margin: 12px 0 6px;
            font-weight: 600;
            color: #fff;
            font-size: 0.9rem;
            display: inline-flex;
            align-items: center;
            padding: 4px 10px;
            border-radius: 999px;
            background: var(--surface-2);
            border: 1px solid var(--border);
        }

        .skill-category-badge {
            display: inline-flex;
            align-items: center;
            padding: 2px 8px;
            border-radius: 999px;
            font-size: 0.7rem;
            font-weight: 600;
            color: #fff;
            margin-left: 6px;
            letter-spacing: 0.2px;
        }
        
        
        #user-input {
            flex: 1;
            padding: 10px 14px;
            border-radius: 10px;
            background-color: var(--surface);
            color: var(--text);
            font-size: 1rem;
            resize: none;
            font-family: inherit;
            border: 1px solid var(--border);
            box-sizing: border-box;
            line-height: 20px;
            min-height: 40px;
            height: 40px;
            overflow-y: hidden;
        }
        
        #user-input::placeholder {
            color: var(--muted);
        }
        
        #user-input:focus {
            outline: none;
            border-color: var(--accent);
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }
        
        #send-btn {
            padding: 8px 14px;
            background: var(--accent);
            color: var(--button-text);
            border: none;
            border-radius: 10px;
            font-size: 0.85rem;
            font-weight: 500;
            font-family: inherit;
            cursor: pointer;
            transition: background-color 0.2s;
            box-shadow: var(--shadow-sm);
        }
        
        #send-btn:hover {
            background-color: var(--accent-strong);
        }
        
        #send-btn:disabled {
            background-color: var(--surface-3);
            color: var(--muted);
            cursor: not-allowed;
            box-shadow: none;
        }
        
        .loading {
            display: inline-block;
            width: 16px;
            height: 16px;
            border: 2px solid var(--surface-3);
            border-radius: 50%;
            border-top-color: var(--accent);
            animation: spin 1s linear infinite;
            margin-right: 8px;
        }
        
        @keyframes spin {
            to { transform: rotate(360deg); }
        }
        
        .tool-call {
            background-color: var(--surface-3);
            border: 1px solid var(--border);
            border-radius: 8px;
            padding: 8px 12px;
            margin: 4px 0;
            font-family: monospace;
            font-size: 0.9rem;
            color: var(--text);
        }
        
        /* Settings Panel */
        .settings-panel {
            display: flex;
            flex-direction: column;
            gap: 20px;
            padding: 0;
            overflow-y: auto;
            min-height: 0;
        }
        
        .settings-section {
            background-color: var(--surface);
            border-radius: 18px;
            padding: 18px;
            border: 1px solid var(--border);
            display: flex;
            flex-direction: column;
            gap: 16px;
            box-shadow: var(--shadow-sm);
        }
        
        .settings-section h3 {
            color: var(--accent);
            font-size: 1rem;
        }
        
        .form-group {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        
        .form-group label {
            display: block;
            margin-bottom: 6px;
            color: var(--muted);
            font-size: 0.9rem;
        }
        
        .form-group input, .form-group select {
            width: 100%;
            padding: 10px;
            border: 1px solid var(--border);
            border-radius: 10px;
            background-color: var(--surface);
            color: var(--text);
            font-size: 0.9rem;
            height: 40px;
            line-height: 22px;
        }
        
        .form-group input:focus {
            outline: none;
            border-color: var(--accent);
        }
        
        .btn {
            padding: 10px 16px;
            border: 1px solid transparent;
            border-radius: 12px;
            cursor: pointer;
            font-size: 0.9rem;
            margin-right: 10px;
            font-weight: 500;
            font-family: inherit;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            box-shadow: var(--shadow-sm);
        }
        
        .btn-primary {
            background: var(--accent);
            color: var(--button-text);
            border-color: var(--accent-strong);
        }
        
        .btn-primary:hover {
            background-color: var(--accent-strong);
        }

        .btn-secondary {
            background: var(--surface);
            color: var(--text);
            border: 1px solid var(--border);
            box-shadow: none;
        }

        .btn-secondary:hover {
            background-color: var(--surface-2);
            border-color: var(--accent);
        }
        
        .btn-danger {
            background-color: var(--danger);
            color: white;
            border-color: var(--danger);
        }
        
        .btn-danger:hover {
            background-color: #dd5555;
        }
        
        .preset-row {
            display: flex;
            flex-wrap: wrap;
            gap: 8px;
        }
        
        .preset-btn {
            background: var(--surface);
            color: var(--text);
            border: 1px solid var(--border);
            padding: 6px 12px;
            border-radius: 8px;
            font-size: 0.75rem;
            font-weight: 500;
            font-family: inherit;
            cursor: pointer;
            box-shadow: none;
        }
        
        .preset-btn:hover {
            background-color: var(--surface-2);
            border-color: var(--accent);
        }
        
        .model-list {
            display: flex;
            flex-direction: column;
            gap: 10px;
        }
        
        .model-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px;
            background-color: var(--surface-2);
            border-radius: 12px;
            border: 1px solid var(--border);
        }
        
        .model-item span {
            color: var(--text);
        }
        
        .model-actions {
            display: flex;
            gap: 8px;
        }
        
        .skill-list {
            display: flex;
            flex-direction: column;
            gap: 10px;
        }
        
        .skill-item {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 12px;
            background-color: var(--surface-2);
            border-radius: 12px;
            border: 1px solid var(--border);
            gap: 12px;
        }
        
        .skill-info {
            display: flex;
            flex-direction: column;
            gap: 2px;
            flex: 1;
        }
        
        .skill-name {
            color: var(--text);
            font-weight: 600;
        }
        
        .skill-desc {
            color: var(--muted);
            font-size: 0.8rem;
        }
        
        .skill-actions {
            display: flex;
            gap: 8px;
        }

        .file-name-wrap {
            position: relative;
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }

        .file-link {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            color: var(--text);
            text-decoration: none;
        }

        .file-link:hover {
            color: var(--accent);
        }

        .file-type-icon {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            width: 22px;
            height: 22px;
            border-radius: 6px;
            font-size: 12px;
            border: 1px solid var(--border);
            background: var(--surface);
        }

        .file-type-image {
            background: rgba(16, 185, 129, 0.18);
            border-color: rgba(16, 185, 129, 0.4);
            color: #10b981;
        }

        .file-type-pdf {
            background: rgba(239, 68, 68, 0.18);
            border-color: rgba(239, 68, 68, 0.4);
            color: #ef4444;
        }

        .file-type-other {
            background: rgba(59, 130, 246, 0.18);
            border-color: rgba(59, 130, 246, 0.4);
            color: #3b82f6;
        }

        .file-hover-preview {
            position: absolute;
            bottom: 100%;
            left: 0;
            margin-bottom: 10px;
            padding: 8px;
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 10px;
            display: none;
            z-index: 10;
            box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
        }

        .file-name-wrap:hover .file-hover-preview {
            display: block;
        }

        .file-hover-img {
            max-width: 360px;
            max-height: 240px;
            border-radius: 8px;
            object-fit: contain;
            display: block;
        }

        .skill-item.disabled {
            opacity: 0.6;
        }
        
        .skill-test-output {
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 12px;
            padding: 12px;
            color: var(--text);
            white-space: pre-wrap;
            min-height: 120px;
        }
        
        .model-actions button {
            padding: 8px 14px;
            font-size: 0.85rem;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-weight: 600;
        }

        .skill-actions button {
            padding: 8px 14px;
            font-size: 0.85rem;
            border: none;
            border-radius: 10px;
            cursor: pointer;
            font-weight: 600;
        }

        .skill-actions .edit-btn {
            background: var(--accent);
            color: var(--button-text);
        }

        .skill-actions .edit-btn:hover {
            background-color: var(--accent-strong);
        }

        .skill-actions .delete-btn {
            background-color: var(--danger);
            color: white;
        }
        
        .model-actions .use-btn {
            background: var(--accent);
            color: var(--button-text);
        }
        
        .model-actions .delete-btn {
            background-color: var(--danger);
            color: white;
        }
        
        /* Logs Panel */
        /* Duplicate definition removed */
        
        /* Tokens Panel */
        .tokens-container {
            display: flex;
            flex: 1;
            padding: 0;
            overflow-y: auto;
            min-height: 0;
            flex-direction: column;
            gap: 16px;
        }
        
        .token-stats {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 12px;
        }
        
        .token-card {
            background-color: var(--surface);
            border-radius: 18px;
            padding: 20px;
            text-align: center;
            border: 1px solid var(--border);
            box-shadow: var(--shadow-sm);
        }
        
        .token-card .value {
            font-size: 1.5rem;
            color: var(--accent);
            font-weight: bold;
        }
        
        .token-card .label {
            color: var(--muted);
            font-size: 0.9rem;
            margin-top: 5px;
        }
        
        .token-detail {
            background-color: var(--surface);
            border-radius: 18px;
            padding: 18px;
            border: 1px solid var(--border);
        }
        
        .token-detail h4 {
            color: var(--accent);
            margin-bottom: 15px;
        }
        
        .token-detail pre {
            white-space: pre-wrap;
            color: var(--muted);
            font-size: 0.85rem;
        }

        .skill-action-row {
            display: flex;
            flex-direction: column;
            gap: 8px;
            align-items: stretch;
        }

        .compact-btn {
            padding: 6px 12px;
            font-size: 0.85rem;
            border-radius: 8px;
        }

        .accent-btn {
            background: var(--accent);
            color: var(--button-text);
            border: none;
            font-weight: 500;
        }

        .accent-btn:hover {
            background-color: var(--accent-strong);
        }

        #run-skill-btn,
        #save-skill-btn {
            background: var(--accent);
            color: var(--button-text);
            border: none;
            padding: 8px 14px;
            border-radius: 10px;
            font-size: 0.85rem;
            font-weight: 500;
            font-family: inherit;
            cursor: pointer;
            box-shadow: var(--shadow-sm);
        }

        #run-skill-btn:hover,
        #save-skill-btn:hover {
            background-color: var(--accent-strong);
        }

        .btn,
        .upload-btn,
        #send-btn,
        #run-skill-btn,
        #save-skill-btn,
        #test-config-btn {
            min-width: 96px;
            height: 36px;
        }

        #refresh-thinking-btn {
            min-width: 34px;
            width: 34px;
            padding: 0;
            font-size: 1rem;
            display: inline-flex;
            align-items: center;
            justify-content: center;
        }

        .skill-action-row .btn {
            width: 100%;
        }

        .form-actions {
            display: flex;
            gap: 14px;
            align-items: center;
            margin-top: 12px;
        }

        .modal-overlay {
            position: fixed;
            inset: 0;
            background: rgba(15, 23, 42, 0.4);
            display: none;
            align-items: center;
            justify-content: center;
            z-index: 9999;
            backdrop-filter: blur(4px);
        }

        .modal-panel {
            width: min(900px, 92vw);
            max-height: 90vh;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 18px;
            display: flex;
            flex-direction: column;
            overflow: hidden;
            box-shadow: var(--shadow-lg);
        }

        .tab-content .modal-overlay {
            position: static;
            inset: auto;
            background: none;
            display: none;
            align-items: stretch;
            justify-content: flex-start;
            padding: 0;
            backdrop-filter: none;
        }

        .tab-content .modal-panel {
            width: 100%;
            max-height: none;
            box-shadow: none;
            border-radius: 14px;
        }

        .modal-header {
            display: flex;
            align-items: center;
            justify-content: space-between;
            padding: 14px 18px;
            border-bottom: 1px solid var(--border);
        }

        .modal-header h3 {
            margin: 0;
            color: var(--accent);
        }

        .modal-close {
            background: var(--surface-2);
            border: 1px solid var(--border);
            color: var(--text);
            font-size: 18px;
            width: 32px;
            height: 32px;
            border-radius: 10px;
            cursor: pointer;
        }

        .modal-body {
            padding: 18px;
            overflow-y: auto;
            background: var(--surface);
        }

        .modal-panel .settings-section {
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 14px;
            padding: 16px;
        }
        
        /* Logs Tab */
        .logs-editor {
            background-color: var(--surface);
            color: var(--text);
            font-family: Consolas, Monaco, 'Andale Mono', 'Ubuntu Mono', monospace;
            display: grid;
            grid-template-columns: 60px 1fr;
            gap: 0;
            flex: 1;
            width: 100%;
            border: 1px solid var(--border);
            min-height: 0;
            border-radius: 14px;
            overflow: hidden;
            position: relative;
            box-shadow: var(--shadow-sm);
        }
        
        .logs-gutter {
            background: var(--surface-3);
            color: var(--muted);
            overflow: hidden;
            user-select: none;
            position: relative;
        }
        
        .logs-gutter-inner {
            padding: 12px 8px;
            text-align: right;
            white-space: pre;
            position: relative;
            transform: translateY(0);
            min-height: 100%;
            font-size: 0.85rem;
            line-height: 1.6;
            font-family: Consolas, Monaco, 'Andale Mono', 'Ubuntu Mono', monospace;
        }
        
        .logs-content {
            padding: 12px 14px;
            margin: 0;
            overflow: auto;
            white-space: pre;
            font-size: 0.85rem;
            line-height: 1.6;
            height: 100%;
        }
        
        .message.thought {
            align-self: flex-start;
            background-color: var(--surface-3);
            border: 1px dashed var(--border);
            font-size: 0.8rem;
            color: var(--muted);
            max-width: 85%;
        }

        .message.thinking-log {
            align-self: flex-start;
            background-color: var(--surface-3);
            border: 1px solid var(--border);
            font-size: 0.8rem;
            color: var(--text);
            width: 100%;
            max-width: 100%;
            text-align: left;
            margin-left: 0;
            margin-right: 0;
            box-sizing: border-box;
        }

        .message.thinking-log .thought-header,
        .message.thinking-log .thought-body {
            text-align: left;
            width: 100%;
            box-sizing: border-box;
        }

        .message.thinking-log .thought-header {
            color: var(--accent);
        }

        .thought-header {
            font-weight: 600;
            cursor: pointer;
            padding-bottom: 6px;
        }

        .thought-body {
            white-space: pre-wrap;
        }

        .thought-body.collapsed {
            display: none;
        }
        
        .message.command {
            align-self: flex-start;
            background-color: var(--surface-3);
            border: 1px dashed var(--border);
            font-size: 0.8rem;
            color: var(--muted);
            max-width: 90%;
            white-space: pre-wrap;
        }
        
        .command-block {
            padding: 8px 10px;
            border-top: 1px dashed var(--border);
        }
        
        .command-block:first-child {
            border-top: none;
        }
        
        .command-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 12px;
        }
        
        .command-meta {
            display: flex;
            flex-direction: column;
            gap: 4px;
            min-width: 0;
        }
        
        .command-title {
            font-weight: 600;
            color: var(--text);
        }
        
        .command-line {
            color: var(--muted);
            word-break: break-word;
        }
        
        .command-toggle {
            background: transparent;
            border: 1px solid var(--border);
            color: var(--muted);
            border-radius: 8px;
            padding: 4px 8px;
            cursor: pointer;
            font-size: 0.75rem;
            white-space: nowrap;
        }
        
        .command-output {
            margin-top: 8px;
            color: var(--text);
            white-space: pre-wrap;
        }
        
        .command-output.collapsed {
            display: none;
        }
        
        @media (max-width: 900px) {
            .app-shell {
                flex-direction: column;
            }
            
            .sidebar {
                width: 100%;
            }
            
            .token-stats {
                grid-template-columns: 1fr;
            }
        }
    </style>
</head>
    <body class="theme-light">
    <header>
        <div class="header-left">
            <h1>Java Claude 智能代理</h1>
        </div>
        <div class="header-right">
            <div class="config-info" id="config-info">加载中...</div>
            <select class="control-select" id="model-select"></select>
            <select class="control-select" id="theme-select">
                <option value="light">浅色</option>
                <option value="dark">深色</option>
            </select>
            <select class="control-select" id="lang-select">
                <option value="zh">中文</option>
                <option value="en">English</option>
                <option value="ja">日本語</option>
                <option value="ko">한국어</option>
                <option value="fr">Français</option>
            </select>
        </div>
    </header>
    
    <main class="app-shell">
        <aside class="sidebar" id="sidebar">
            <div class="tab-nav">
                <div class="tab-session-wrap">
                    <button class="tab-btn active" data-tab="chat" id="session-menu-btn"><span class="tab-icon">💬</span><span class="tab-new-icon" id="new-session-btn">＋</span><span class="tab-label">对话</span></button>
                    <div class="session-menu-panel" id="session-menu-panel">
                        <div class="session-list" id="session-list"></div>
                    </div>
                </div>
                    <button class="tab-btn" data-tab="files"><span class="tab-icon">📁</span><span class="tab-label">文件</span></button>
                <button class="tab-btn" data-tab="skills"><span class="tab-icon">🛠️</span><span class="tab-label">技能</span></button>
                <button class="tab-btn" data-tab="settings"><span class="tab-icon">🧠</span><span class="tab-label">模型</span></button>
                <button class="tab-btn" data-tab="logs"><span class="tab-icon">📜</span><span class="tab-label">日志</span></button>
                <button class="tab-btn" data-tab="tokens"><span class="tab-icon">💠</span><span class="tab-label">费用</span></button>
            </div>
            <button class="sidebar-toggle" id="sidebar-toggle">≡</button>
        </aside>
        <section class="tab-panel">
            <div id="chat-tab" class="tab-content active">
                <div class="chat-layout">
                    <div id="chat-container">
                        <div class="message system welcome">
欢迎！我是 Claude Code 风格的 AI 编程助手。
您可以让我帮助您完成编码任务、文件操作等。
                        </div>
                    </div>
                    <div class="input-container">
                        <div id="chat-file-preview" class="chat-file-preview hidden">
                            <button id="chat-file-preview-close" class="chat-preview-close" type="button">×</button>
                            <div id="chat-file-preview-list" class="chat-file-preview-list"></div>
                        </div>
                        <div class="input-row">
                            <button id="chat-upload-btn" class="upload-btn accent-btn">上传</button>
                            <input type="file" id="chat-upload-input" style="display:none" />
                            <select id="chat-file-select" class="control-select chat-file-select hidden" multiple size="4"></select>
                            <textarea id="user-input" placeholder="输入您的消息..." rows="1"></textarea>
                            <button id="send-btn">发送</button>
                            <button id="refresh-thinking-btn" class="upload-btn accent-btn">⟳</button>
                        </div>
                    </div>
                </div>
            </div>
            <div id="files-tab" class="tab-content">
                <div class="settings-panel">
                    <div class="settings-section">
                        <h3>文件管理</h3>
                        <div class="form-group">
                            <button id="file-upload-btn" class="upload-btn accent-btn">上传文件</button>
                            <input type="file" id="file-upload-input" style="display:none" />
                        </div>
                        <div class="form-group">
                            <input type="text" id="file-search-input" class="control-input" placeholder="搜索文件">
                        </div>
                        <div class="form-group">
                            <select id="file-filter-select" class="control-select">
                                <option value="all">全部</option>
                                <option value="upload">上传</option>
                                <option value="output">输出</option>
                            </select>
                        </div>
                        <div id="file-list" class="skill-list"></div>
                    </div>
                </div>
            </div>
            <div id="settings-tab" class="tab-content">
                <div class="settings-panel">
                    <div class="settings-section">
                        <h3>已保存的模型配置</h3>
                        <div id="model-list" class="model-list">
                            <div>加载中...</div>
                        </div>
                        <button id="show-model-form-btn" class="btn btn-secondary compact-btn accent-btn">新增模型</button>
                        <div id="model-modal" class="modal-overlay">
                            <div class="modal-panel">
                                <div class="modal-header">
                                    <h3>添加新模型配置</h3>
                                    <button id="model-modal-close" class="modal-close">×</button>
                                </div>
                                <div class="modal-body">
                                    <div class="settings-section" id="model-create-section">
                                        <div class="form-group">
                                            <label>配置名称</label>
                                            <input type="text" id="config-name" placeholder="例如: claude-sonnet">
                                        </div>
                                        <div class="form-group">
                                            <label>Model ID</label>
                                            <input type="text" id="config-model" placeholder="例如: claude-sonnet-4-20250514">
                                        </div>
                                        <div class="form-group">
                                            <label>快速预设</label>
                                            <div class="preset-row">
                                                <button type="button" class="preset-btn" onclick="setPreset('claude', 'claude-sonnet-4-20250514', 'https://api.anthropic.com')">Claude</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('deepseek-chat', 'deepseek-chat', 'https://api.deepseek.com')">DeepSeek-Chat</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('deepseek-reasoner', 'deepseek-reasoner', 'https://api.deepseek.com')">DeepSeek-Reasoner</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('openai', 'gpt-4o', 'https://api.openai.com/v1')">OpenAI</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('openrouter', 'openrouter/auto', 'https://openrouter.ai/api/v1')">OpenRouter</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('qwen', 'qwen3.5-plus', 'https://dashscope.aliyuncs.com/v1')">阿里云(Qwen)</button>
                                                <button type="button" class="preset-btn" onclick="setPreset('glm', 'glm-4', 'https://open.bigmodel.cn/api/paas/v4')">GLM</button>
                                            </div>
                                        </div>
                                        <div class="form-group">
                                            <label>API Key</label>
                                            <input type="password" id="config-api-key" placeholder="sk-xxx">
                                        </div>
                                        <div class="form-group">
                                            <label>API 地址 (可选)</label>
                                            <select class="control-select" id="config-base-url-preset">
                                                <option value="">自定义</option>
                                                <option value="https://api.anthropic.com">Anthropic</option>
                                                <option value="https://api.openai.com/v1">OpenAI</option>
                                                <option value="https://api.deepseek.com">DeepSeek</option>
                                                <option value="https://openrouter.ai/api/v1">OpenRouter</option>
                                                <option value="https://dashscope.aliyuncs.com/v1">阿里云(Qwen)</option>
                                                <option value="https://open.bigmodel.cn/api/paas/v4">GLM</option>
                                            </select>
                                            <input type="text" id="config-base-url" placeholder="https://api.anthropic.com">
                                        </div>
                                        <div class="form-group">
                                            <label>代理主机 (可选)</label>
                                            <input type="text" id="config-proxy-host" placeholder="127.0.0.1">
                                        </div>
                                        <div class="form-group">
                                            <label>代理端口 (可选)</label>
                                            <input type="number" id="config-proxy-port" placeholder="10809">
                                        </div>
                                        <div class="form-group">
                                            <div class="form-actions">
                                                <button type="button" class="btn btn-secondary" id="test-config-btn">测试模型</button>
                                                <button type="button" class="btn btn-primary" id="save-config-btn">保存配置</button>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div id="logs-tab" class="tab-content">
                <div class="panel">
                    <div class="panel-title">日志输出</div>
                    <div class="logs-editor" id="logs-editor">
                        <div class="logs-gutter" id="logs-gutter">
                            <div class="logs-gutter-inner" id="logs-gutter-inner">1</div>
                        </div>
                        <pre class="logs-content" id="logs-content">加载日志中...</pre>
                    </div>
                </div>
            </div>
            <div id="tokens-tab" class="tab-content">
                <div class="tokens-container">
                    <div class="token-stats">
                        <div class="token-card">
                            <div class="value" id="total-input">0</div>
                            <div class="label">输入Token</div>
                        </div>
                        <div class="token-card">
                            <div class="value" id="total-output">0</div>
                            <div class="label">输出Token</div>
                        </div>
                        <div class="token-card">
                            <div class="value" id="total-tokens">0</div>
                            <div class="label">总Token</div>
                        </div>
                        <div class="token-card">
                            <div class="value" id="total-cost">$0</div>
                            <div class="label">预估费用</div>
                        </div>
                    </div>
                    <div class="token-detail">
                        <h4>Token 详情</h4>
                        <pre id="token-detail-content">加载中...</pre>
                    </div>
                    <div class="token-detail">
                        <h4>常见费用</h4>
                        <pre id="token-pricing-content">加载中...</pre>
                    </div>
                </div>
            </div>
            <div id="skills-tab" class="tab-content">
                <div class="settings-panel">
                    <div class="settings-section">
                        <h3>已注册技能</h3>
                        <div id="skill-list" class="skill-list"></div>
                        <div class="skill-action-row">
                            <button id="show-skill-form-btn" class="btn btn-secondary compact-btn accent-btn">新增技能</button>
                            <button id="show-skill-test-btn" class="btn btn-secondary compact-btn accent-btn">技能测试</button>
                        </div>
                        <div id="skill-modal" class="modal-overlay">
                            <div class="modal-panel">
                                <div class="modal-header">
                                    <h3 id="skill-modal-title">自定义技能</h3>
                                    <button id="skill-modal-close" class="modal-close">×</button>
                                </div>
                                <div class="modal-body">
                                    <div class="settings-section" id="skill-custom-section" style="display:none">
                                        <h3>自定义技能</h3>
                                        <div class="form-group">
                                            <label>技能名称</label>
                                            <input type="text" id="skill-name" placeholder="例如: write_summary">
                                        </div>
                                        <div class="form-group">
                                            <label>分类</label>
                                            <input type="text" id="skill-category" placeholder="例如: 资讯简报" list="skill-category-list">
                                            <datalist id="skill-category-list"></datalist>
                                        </div>
                                        <div class="form-group">
                                            <label>描述</label>
                                            <input type="text" id="skill-desc" placeholder="描述技能用途">
                                        </div>
                                        <div class="form-group">
                                            <label>模板</label>
                                            <textarea id="skill-template" placeholder="例如: 请根据以下内容生成总结: {{input}}" rows="4"></textarea>
                                        </div>
                                        <div class="form-group">
                                            <button id="save-skill-btn">保存技能</button>
                                        </div>
                                    </div>
                                    <div class="settings-section" id="skill-test-section" style="display:none">
                                        <h3>技能测试</h3>
                                        <div class="form-group">
                                            <label>分类筛选</label>
                                            <select id="skill-test-category-filter" class="control-select"></select>
                                        </div>
                                        <div class="form-group">
                                            <label>选择技能</label>
                                            <select id="skill-test-select" class="control-select"></select>
                                        </div>
                                        <div class="form-group">
                                            <label>选择文件</label>
                                            <div class="input-row">
                                                <select id="skill-file-select" class="control-select"></select>
                                                <button id="skill-upload-btn" class="upload-btn accent-btn">上传文件</button>
                                                <input type="file" id="skill-file-input" style="display:none" />
                                            </div>
                                        </div>
                                        <div class="form-group">
                                            <label>输入内容</label>
                                            <textarea id="skill-test-input" rows="4" placeholder="输入测试内容"></textarea>
                                        </div>
                                        <div class="form-group">
                                            <button id="run-skill-btn">运行技能</button>
                                        </div>
                                        <div class="skill-test-output" id="skill-test-output">暂无输出</div>
                                        <a class="attachment-link" id="skill-output-download" style="display:none" href="#" target="_blank">下载结果</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </main>
    
    <script src="${pageContext.request.contextPath}/static/js/app.js?v=202603010030"></script>
</body>
</html>
