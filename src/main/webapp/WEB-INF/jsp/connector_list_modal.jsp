<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Connector List</title>
    <style>
        body {
            font-family: "MS Sans Serif", Arial, sans-serif;
            background-color: #f0f0f0;
            margin: 0;
            padding: 10px;
        }
        .window {
            background-color: white;
            border: 2px solid #808080;
            box-shadow: 1px 1px 3px rgba(0,0,0,0.3);
            width: 90%;
            max-width: 1000px;
            margin: 0 auto;
        }
        .header {
            background-color: #000080;
            color: white;
            padding: 4px 6px;
            font-weight: bold;
            font-size: 11px;
        }
        .content {
            padding: 10px;
        }
        .controls {
            margin-bottom: 15px;
            display: flex;
            gap: 10px;
            align-items: center;
        }
        .controls label {
            font-weight: bold;
            font-size: 11px;
        }
        .controls select {
            padding: 4px;
            border: 1px solid #a0a0a0;
            font-family: Arial, sans-serif;
            font-size: 11px;
        }
        .tree-container {
            background-color: white;
            border: 1px solid #c0c0c0;
            overflow-y: auto;
            height: 400px;
            padding: 5px;
            font-size: 11px;
        }
        .tree-item {
            padding: 4px 0;
            cursor: pointer;
            user-select: none;
        }
        .tree-item:hover {
            background-color: #e6f2ff;
        }
        .tree-item-text {
            display: inline-block;
            padding: 2px 4px;
        }
        .tree-item.selected .tree-item-text {
            background-color: #000080;
            color: white;
        }
        .tree-item-icon {
            display: inline-block;
            width: 16px;
            text-align: center;
            margin-right: 4px;
        }
        .tree-item-children {
            margin-left: 20px;
            max-height: 0;
            overflow: hidden;
            transition: max-height 0.2s ease;
        }
        .tree-item-children.expanded {
            max-height: 9999px;
        }
        .tree-item.expanded > .tree-item-children {
            max-height: 9999px;
        }
        .tree-toggle {
            display: inline-block;
            width: 12px;
            text-align: center;
            cursor: pointer;
            margin-right: 2px;
        }
        .button-section {
            margin-top: 15px;
            display: flex;
            gap: 10px;
        }
        button, input[type="button"], input[type="submit"] {
            background-color: #c0c0c0;
            border: 2px outset #dfdfdf;
            border-right: 2px solid #808080;
            border-bottom: 2px solid #808080;
            padding: 4px 12px;
            font-family: Arial, sans-serif;
            font-size: 11px;
            cursor: pointer;
        }
        button:active, input[type="button"]:active, input[type="submit"]:active {
            border-style: inset;
            border-top: 2px solid #808080;
            border-left: 2px solid #808080;
            border-right: 2px solid #dfdfdf;
            border-bottom: 2px solid #dfdfdf;
        }
        button:disabled, input[type="button"]:disabled, input[type="submit"]:disabled {
            color: #808080;
            cursor: not-allowed;
        }
    </style>
</head>
<body>
<div class="window">
    <div class="header">Connector Navigation</div>

    <div class="content">
        <!-- Project Selection -->
        <div class="controls">
            <label for="projectSelect">Project:</label>
            <select id="projectSelect" onchange="loadTree()">
                <option value="">-- Select Project --</option>
                <c:forEach var="project" items="${projects}">
                    <option value="${project.id}" ${project.id == selectedProjectId ? 'selected' : ''}>${project.name}</option>
                </c:forEach>
            </select>
        </div>

        <!-- Tree View -->
        <div class="tree-container" id="treeContainer">
            <div id="treeContent" style="display: none;">
                <!-- Tree will be loaded here -->
            </div>
            <div id="loadingMessage" style="text-align: center; color: #999;">Select a project to view connectors</div>
        </div>

        <!-- Button Section -->
        <div class="button-section">
            <input type="button" value="Edit Selected" id="editButton" disabled onclick="editSelectedConnector()"/>
            <input type="button" value="Close" onclick="closeWindow()"/>
        </div>
    </div>
</div>

<script>
    let selectedConnectorId = null;
    const editButton = document.getElementById('editButton');

    function loadTree() {
        const projectId = document.getElementById('projectSelect').value;
        if (!projectId) {
            document.getElementById('treeContent').style.display = 'none';
            document.getElementById('loadingMessage').style.display = 'block';
            editButton.disabled = true;
            selectedConnectorId = null;
            return;
        }

        const loadingMessage = document.getElementById('loadingMessage');
        const treeContent = document.getElementById('treeContent');
        loadingMessage.style.display = 'block';
        treeContent.style.display = 'none';

        fetch(`/admin/datacard/api/projects/${projectId}/tree`)
            .then(response => response.json())
            .then(data => {
                const tree = renderTree(data);
                treeContent.innerHTML = tree;
                treeContent.style.display = 'block';
                loadingMessage.style.display = 'none';
                attachTreeEventHandlers();
            })
            .catch(error => {
                console.error('Failed to load tree:', error);
                loadingMessage.textContent = 'Failed to load tree. Please try again.';
                loadingMessage.style.display = 'block';
            });
    }

    function renderTree(node) {
        const icons = {
            'project': '🏢',
            'subsystem': '📦',
            'unit': '🔧',
            'connector': '🔌'
        };

        let html = `<div class="tree-item" data-node-type="${node.nodeType}" data-node-id="${node.nodeId}">`;
        
        if (node.children && node.children.length > 0) {
            html += `<span class="tree-toggle" onclick="toggleNode(event)">▶</span>`;
        } else {
            html += `<span class="tree-toggle"></span>`;
        }
        
        html += `<span class="tree-item-icon">${icons[node.nodeType] || '●'}</span>`;
        html += `<span class="tree-item-text" onclick="selectItem(event)">${node.label}</span>`;

        if (node.children && node.children.length > 0) {
            html += `<div class="tree-item-children">`;
            for (const child of node.children) {
                html += renderTree(child);
            }
            html += `</div>`;
        }

        html += `</div>`;
        return html;
    }

    function attachTreeEventHandlers() {
        document.querySelectorAll('.tree-item').forEach(item => {
            item.addEventListener('click', (e) => {
                if (e.target.classList.contains('tree-item-text')) {
                    selectItem(e);
                }
            });
        });
    }

    function toggleNode(event) {
        event.stopPropagation();
        const treeItem = event.target.closest('.tree-item');
        const children = treeItem.querySelector('.tree-item-children');
        
        if (children) {
            children.classList.toggle('expanded');
            const toggle = event.target;
            toggle.textContent = children.classList.contains('expanded') ? '▼' : '▶';
        }
    }

    function selectItem(event) {
        event.stopPropagation();
        
        // Remove previous selection
        document.querySelectorAll('.tree-item.selected').forEach(item => {
            item.classList.remove('selected');
        });

        const treeItem = event.target.closest('.tree-item');
        const nodeType = treeItem.dataset.nodeType;
        
        // Only allow selection of connectors
        if (nodeType === 'connector') {
            treeItem.classList.add('selected');
            selectedConnectorId = treeItem.dataset.nodeId;
            editButton.disabled = false;
        } else {
            selectedConnectorId = null;
            editButton.disabled = true;
        }
    }

    function editSelectedConnector() {
        if (selectedConnectorId) {
            window.location.href = `/admin/datacard/eid/${selectedConnectorId}`;
        }
    }

    function closeWindow() {
        history.back();
    }

    // Load tree on page load if project is pre-selected
    window.addEventListener('load', () => {
        const projectSelect = document.getElementById('projectSelect');
        if (projectSelect.value) {
            loadTree();
        }
    });
</script>
</body>
</html>
