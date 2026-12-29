<!DOCTYPE html>
<html>
<head>
    <title>Add New Connector</title>
    <style>
        body {
            margin: 0;
            font-family: Tahoma, Arial, sans-serif;
            background: #d4d0c8;
            color: #000;
            font-size: 13px;
        }

        .window-shell {
            max-width: 1220px;
            margin: 18px auto;
            border: 1px solid #7f7f7f;
            background: #f0f0f0;
            box-shadow: inset 1px 1px #fff, inset -1px -1px #b8b8b8;
            padding: 10px;
        }

        .window-title {
            background: linear-gradient(#1d4e99, #083772);
            color: #fff;
            font-weight: bold;
            padding: 6px 10px;
            border: 1px solid #08204f;
            margin-bottom: 10px;
        }

        .toolbar {
            display: flex;
            align-items: center;
            gap: 10px;
            border: 1px solid #b2b2b2;
            background: #e8e8e8;
            padding: 8px;
            margin-bottom: 10px;
        }

        .toolbar label {
            color: #ff0000;
            font-weight: bold;
        }

        .toolbar select,
        .toolbar button,
        .toolbar a {
            height: 28px;
            border: 1px solid #8d8d8d;
            background: #f7f7f7;
            font-size: 12px;
            text-decoration: none;
            color: #000;
            padding: 4px 10px;
        }

        .workspace {
            border: 1px solid #b2b2b2;
            display: grid;
            grid-template-columns: 65% 35%;
            min-height: 560px;
        }

        .form-pane, .tree-pane {
            padding: 12px;
            border-right: 1px solid #c2c2c2;
        }

        .tree-pane {
            border-right: none;
            background: #f7f7f7;
        }

        .pane-header {
            font-weight: bold;
            border: 1px solid #bcbcbc;
            background: #ececec;
            padding: 6px 8px;
            margin-bottom: 10px;
        }

        .data-form {
            border: 1px solid #bebebe;
            background: #f0f0f0;
            padding: 12px;
        }

        .row {
            display: grid;
            grid-template-columns: 160px 1fr;
            align-items: center;
            margin-bottom: 8px;
            gap: 8px;
        }

        .row-inline {
            display: grid;
            grid-template-columns: 160px 1fr 90px 1fr;
            align-items: center;
            margin-bottom: 8px;
            gap: 8px;
        }

        .data-form label {
            text-align: right;
            color: #ff0000;
            font-weight: bold;
            padding-right: 6px;
        }

        .data-form input,
        .data-form select {
            width: 100%;
            height: 27px;
            border: 1px solid #9f9f9f;
            background: #fff;
            padding: 3px 6px;
            font-size: 12px;
        }

        .helper-input {
            margin-top: 6px;
            display: none;
        }

        .actions {
            text-align: right;
            margin-top: 14px;
        }

        .actions button {
            min-width: 90px;
            margin-left: 8px;
            height: 30px;
            border: 1px solid #8e8e8e;
            background: #dddddd;
            cursor: pointer;
            font-size: 12px;
        }

        .actions button:hover {
            background: #cfcfcf;
        }

        .message {
            margin-bottom: 10px;
            border: 1px solid;
            padding: 8px;
            font-weight: bold;
        }

        .message.error {
            border-color: #cc0000;
            color: #cc0000;
            background: #ffecec;
        }

        .message.success {
            border-color: #0a8d22;
            color: #0a8d22;
            background: #efffed;
        }

        .tree-box {
            border: 1px inset #c1c1c1;
            background: #fff;
            height: 500px;
            overflow: auto;
            padding: 8px;
        }

        .tree-root {
            margin: 0;
            padding-left: 18px;
            list-style: none;
        }

        .tree-root li {
            margin: 4px 0;
        }

        .node-row {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            cursor: pointer;
            user-select: none;
        }

        .toggle {
            width: 14px;
            display: inline-block;
            text-align: center;
        }

        .folder-icon {
            width: 12px;
            height: 10px;
            border: 1px solid #666;
            background: #f6d771;
            display: inline-block;
        }

        .node-children {
            padding-left: 20px;
            margin: 2px 0;
            list-style: none;
        }

        .collapsed {
            display: none;
        }
    </style>
</head>
<body>

<%
    java.util.List projects = (java.util.List) request.getAttribute("projects");
    java.util.List subsystems = (java.util.List) request.getAttribute("subsystems");
    java.util.List panels = (java.util.List) request.getAttribute("panels");
    java.util.List types = (java.util.List) request.getAttribute("types");
    java.util.List polarities = (java.util.List) request.getAttribute("polarities");
    java.util.List pinCounts = (java.util.List) request.getAttribute("pinCounts");
    Long selectedProjectId = (Long) request.getAttribute("selectedProjectId");
    String newOptionToken = (String) request.getAttribute("newOptionToken");
%>

<div class="window-shell">
    <div class="window-title">Datacard Editor - Add New Connector</div>

    <% String success = (String) request.getAttribute("success"); %>
    <% if (success != null && !success.isBlank()) { %>
    <div class="message success"><%= success %></div>
    <% } %>

    <% String error = (String) request.getAttribute("error"); %>
    <% if (error != null && !error.isBlank()) { %>
    <div class="message error"><%= error %></div>
    <% } %>

    <div class="toolbar">
        <label for="projectPicker">Project</label>
        <select id="projectPicker">
            <option value="">-- Select Project --</option>
            <%
                for (Object obj : projects) {
                    com.company.usercreation.model.DcProject project = (com.company.usercreation.model.DcProject) obj;
                    String selected = selectedProjectId != null && selectedProjectId.equals(project.getId()) ? "selected" : "";
            %>
            <option value="<%= project.getId() %>" <%= selected %>><%= project.getName() %></option>
            <%
                }
            %>
        </select>
        <button type="button" onclick="loadProject()">Load</button>
        <a href="${pageContext.request.contextPath}/admin/datacard/projects/new">1. Create New Project</a>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
    </div>

    <div class="workspace">
        <div class="form-pane">
            <div class="pane-header">Connector Definition Form</div>

            <form class="data-form" method="post" action="${pageContext.request.contextPath}/admin/datacard/connectors">
                <input type="hidden" id="projectId" name="projectId" value="<%= selectedProjectId == null ? "" : selectedProjectId %>">

                <div class="row">
                    <label for="subsystemSelection">Subsystem</label>
                    <div>
                        <select id="subsystemSelection" name="subsystemSelection" required>
                            <option value="">-- Select Subsystem --</option>
                            <option value="<%= newOptionToken %>">[Create New Subsystem]</option>
                            <%
                                for (Object obj : subsystems) {
                                    com.company.usercreation.model.DcSubsystem subsystem = (com.company.usercreation.model.DcSubsystem) obj;
                            %>
                            <option value="<%= subsystem.getId() %>" data-sub-id="<%= subsystem.getSubIdCode() %>"><%= subsystem.getName() %></option>
                            <%
                                }
                            %>
                        </select>
                        <input class="helper-input" type="text" id="newSubsystemName" name="newSubsystemName" placeholder="Enter new Subsystem name">
                    </div>
                </div>

                <div class="row">
                    <label for="subIdCode">Sub. ID</label>
                    <input type="text" id="subIdCode" name="subIdCode" maxlength="64" required>
                </div>

                <div class="row">
                    <label for="unitSelection">Unit Desc.</label>
                    <div>
                        <select id="unitSelection" name="unitSelection" required>
                            <option value="">-- Select Unit --</option>
                            <option value="<%= newOptionToken %>">[Create New Unit]</option>
                        </select>
                        <input class="helper-input" type="text" id="newUnitDescription" name="newUnitDescription" placeholder="Enter new Unit description">
                    </div>
                </div>

                <div class="row-inline">
                    <label for="unitIdCode">Unit ID</label>
                    <input type="text" id="unitIdCode" name="unitIdCode" maxlength="64" required>
                    <label for="panelType">Panel</label>
                    <select id="panelType" name="panelType" required>
                        <option value="">-- Select --</option>
                        <%
                            for (Object panel : panels) {
                        %>
                        <option value="<%= panel %>"><%= panel %></option>
                        <%
                            }
                        %>
                    </select>
                </div>

                <div class="row">
                    <label for="connectorCode">Connector Code</label>
                    <input type="text" id="connectorCode" name="connectorCode" maxlength="64" required>
                </div>

                <div class="row">
                    <label for="type">Type</label>
                    <select id="type" name="type" required>
                        <option value="">-- Select --</option>
                        <%
                            for (Object type : types) {
                        %>
                        <option value="<%= type %>"><%= type %></option>
                        <%
                            }
                        %>
                    </select>
                </div>

                <div class="row">
                    <label for="polarity">Polarity</label>
                    <select id="polarity" name="polarity" required>
                        <option value="">-- Select --</option>
                        <%
                            for (Object pol : polarities) {
                        %>
                        <option value="<%= pol %>"><%= pol %></option>
                        <%
                            }
                        %>
                    </select>
                </div>

                <div class="row">
                    <label for="noOfPins">No. of Pins</label>
                    <select id="noOfPins" name="noOfPins" required>
                        <option value="">-- Select --</option>
                        <%
                            for (Object pin : pinCounts) {
                        %>
                        <option value="<%= pin %>"><%= pin %></option>
                        <%
                            }
                        %>
                    </select>
                </div>

                <div class="actions">
                    <button type="submit">Add</button>
                    <button type="button" onclick="window.location='${pageContext.request.contextPath}/admin/dashboard'">Cancel</button>
                </div>
            </form>
        </div>

        <div class="tree-pane">
            <div class="pane-header">Hierarchy View</div>
            <div class="tree-box" id="treeHost">
                <ul class="tree-root">
                    <li>
                        <div class="node-row">
                            <span class="folder-icon"></span>
                            <strong>SpaceCraft</strong>
                        </div>
                        <ul class="node-children" id="dynamicTree"></ul>
                    </li>
                </ul>
            </div>
        </div>
    </div>
</div>

<script>
    const contextPath = '${pageContext.request.contextPath}';
    const NEW_TOKEN = '<%= newOptionToken %>';

    const subsystemSelect = document.getElementById('subsystemSelection');
    const unitSelect = document.getElementById('unitSelection');
    const newSubsystemInput = document.getElementById('newSubsystemName');
    const newUnitInput = document.getElementById('newUnitDescription');
    const subIdCodeInput = document.getElementById('subIdCode');
    const unitIdCodeInput = document.getElementById('unitIdCode');
    const panelSelect = document.getElementById('panelType');
    const projectPicker = document.getElementById('projectPicker');

    function loadProject() {
        const projectId = projectPicker.value;
        if (!projectId) {
            alert('Please select a project.');
            return;
        }
        window.location = contextPath + '/admin/datacard/connectors/new?projectId=' + projectId;
    }

    function updateSubsystemMode() {
        const selected = subsystemSelect.value;
        newSubsystemInput.style.display = selected === NEW_TOKEN ? 'block' : 'none';
        newSubsystemInput.required = selected === NEW_TOKEN;

        if (selected && selected !== NEW_TOKEN) {
            const option = subsystemSelect.options[subsystemSelect.selectedIndex];
            subIdCodeInput.value = option.dataset.subId || '';
            fetchUnits(selected);
        } else {
            subIdCodeInput.value = '';
            resetUnitSelect();
        }
    }

    function updateUnitMode() {
        const selected = unitSelect.value;
        newUnitInput.style.display = selected === NEW_TOKEN ? 'block' : 'none';
        newUnitInput.required = selected === NEW_TOKEN;

        if (selected && selected !== NEW_TOKEN) {
            const option = unitSelect.options[unitSelect.selectedIndex];
            unitIdCodeInput.value = option.dataset.unitId || '';
            if (option.dataset.panelType) {
                panelSelect.value = option.dataset.panelType;
            }
        } else {
            unitIdCodeInput.value = '';
        }
    }

    function resetUnitSelect() {
        unitSelect.innerHTML = '<option value="">-- Select Unit --</option><option value="' + NEW_TOKEN + '">[Create New Unit]</option>';
        updateUnitMode();
    }

    async function fetchUnits(subsystemId) {
        resetUnitSelect();
        const response = await fetch(contextPath + '/admin/datacard/api/subsystems/' + subsystemId + '/units');
        if (!response.ok) {
            return;
        }
        const units = await response.json();
        units.forEach(unit => {
            const option = document.createElement('option');
            option.value = unit.id;
            option.textContent = unit.description;
            option.dataset.unitId = unit.unitIdCode;
            option.dataset.panelType = unit.panelType;
            unitSelect.appendChild(option);
        });
    }

    function createNodeElement(node) {
        const item = document.createElement('li');
        const row = document.createElement('div');
        row.className = 'node-row';

        const toggle = document.createElement('span');
        toggle.className = 'toggle';
        toggle.textContent = node.children && node.children.length ? '-' : '';
        row.appendChild(toggle);

        const icon = document.createElement('span');
        icon.className = 'folder-icon';
        row.appendChild(icon);

        const label = document.createElement('span');
        label.textContent = node.label;
        row.appendChild(label);

        item.appendChild(row);

        const childList = document.createElement('ul');
        childList.className = 'node-children';
        item.appendChild(childList);

        if (node.children && node.children.length) {
            node.children.forEach(child => childList.appendChild(createNodeElement(child)));
            row.addEventListener('click', () => {
                const collapsed = childList.classList.toggle('collapsed');
                toggle.textContent = collapsed ? '+' : '-';
            });
        }
        return item;
    }

    async function loadTree() {
        const projectId = projectPicker.value;
        const treeContainer = document.getElementById('dynamicTree');
        treeContainer.innerHTML = '';
        if (!projectId) {
            return;
        }

        const response = await fetch(contextPath + '/admin/datacard/api/projects/' + projectId + '/tree');
        if (!response.ok) {
            return;
        }

        const projectNode = await response.json();
        treeContainer.appendChild(createNodeElement(projectNode));
    }

    subsystemSelect.addEventListener('change', updateSubsystemMode);
    unitSelect.addEventListener('change', updateUnitMode);
    projectPicker.addEventListener('change', loadTree);

    updateSubsystemMode();
    updateUnitMode();
    loadTree();
</script>

</body>
</html>
