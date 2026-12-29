<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>EID Editor - ${connector.connectorCode}</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: #f0f0f0;
            padding: 20px;
            margin: 0;
        }
        
        .container {
            max-width: 1800px;
            margin: 0 auto;
            background-color: white;
            padding: 20px;
            border-radius: 5px;
            box-shadow: 0 2px 5px rgba(0,0,0,0.1);
        }
        
        h1 {
            text-align: center;
            color: #333;
        }
        
        .alert {
            padding: 10px;
            margin-bottom: 15px;
            border-radius: 4px;
        }
        
        .alert-success {
            background-color: #d4edda;
            color: #155724;
            border: 1px solid #c3e6cb;
        }
        
        .alert-error {
            background-color: #f8d7da;
            color: #721c24;
            border: 1px solid #f5c6cb;
        }
        
        /* Header Section */
        .header-section {
            margin-bottom: 30px;
            border: 2px solid #333;
            background-color: #fafafa;
        }
        
        .header-table {
            width: 100%;
            border-collapse: collapse;
        }
        
        .header-table td {
            padding: 10px;
            border: 1px solid #666;
            vertical-align: middle;
        }
        
        .header-label {
            font-weight: bold;
            background-color: #e0e0e0;
            width: 15%;
        }
        
        .header-value {
            background-color: white;
            width: 35%;
        }
        
        .connector-name {
            color: red;
            font-weight: bold;
            font-size: 1.1em;
        }
        
        .freeze-button-cell {
            text-align: center;
            background-color: #28a745;
            padding: 5px;
        }
        
        #freezeBtn {
            background-color: #28a745;
            color: white;
            border: 2px solid #1e7e34;
            padding: 10px 30px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            border-radius: 5px;
        }
        
        #freezeBtn:hover {
            background-color: #218838;
        }
        
        /* EID Grid Section */
        .eid-grid-section {
            margin-top: 20px;
            overflow-x: auto;
        }
        
        .eid-table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
        }
        
        .eid-table th {
            background-color: #4a4a4a;
            color: white;
            padding: 10px 5px;
            border: 1px solid #333;
            text-align: center;
            font-weight: bold;
            position: sticky;
            top: 0;
            z-index: 10;
        }
        
        .eid-table td {
            padding: 5px;
            border: 1px solid #999;
            background-color: white;
        }
        
        .eid-table input[type="text"] {
            width: 100%;
            padding: 5px;
            border: 1px solid #ccc;
            box-sizing: border-box;
            font-size: 13px;
        }
        
        .eid-table select {
            width: 100%;
            padding: 5px;
            border: 1px solid #ccc;
            box-sizing: border-box;
            font-size: 13px;
            background-color: white;
        }
        
        .destination-cell {
            min-width: 300px;
        }
        
        .destination-selects {
            display: flex;
            gap: 5px;
        }
        
        .destination-selects select {
            flex: 1;
        }
        
        .pin-number-col { width: 60px; }
        .sig-col { width: 100px; }
        .amp-col { width: 100px; }
        .functional-col { width: 180px; }
        .route-col { width: 80px; }
        .wire-col { width: 80px; }
        .gauge-col { width: 80px; }
        .patch-col { width: 80px; }
        
        .back-link {
            display: inline-block;
            margin-bottom: 15px;
            color: #007bff;
            text-decoration: none;
        }
        
        .back-link:hover {
            text-decoration: underline;
        }
    </style>
    <script src="https://code.jquery.com/jquery-3.6.0.min.js"></script>
</head>
<body>
    <div class="container">
        <a href="/admin/datacard/manage" class="back-link">← Back to Manage</a>
        
        <h1>Electrical Interconnection Definition (EID) Editor</h1>
        
        <c:if test="${not empty success}">
            <div class="alert alert-success">${success}</div>
        </c:if>
        
        <c:if test="${not empty error}">
            <div class="alert alert-error">${error}</div>
        </c:if>
        
        <!-- READ-ONLY HEADER SECTION -->
        <div class="header-section">
            <table class="header-table">
                <tr>
                    <td class="header-label">Subsystem Name</td>
                    <td class="header-value">${connector.unit.subsystem.name}</td>
                    <td class="header-label">Connector Name</td>
                    <td class="header-value"><span class="connector-name">${connector.connectorCode}</span></td>
                </tr>
                <tr>
                    <td class="header-label">Unit Name</td>
                    <td class="header-value">${connector.unit.description}</td>
                    <td class="header-label">Connector Type</td>
                    <td class="header-value">${connector.type}</td>
                </tr>
                <tr>
                    <td class="header-label">Polarity</td>
                    <td class="header-value">${connector.polarity}</td>
                    <td class="header-label">Panel</td>
                    <td class="header-value">${connector.unit.panel}</td>
                </tr>
                <tr>
                    <td class="header-label">Sub. ID</td>
                    <td class="header-value">${connector.unit.subsystem.subIdCode}</td>
                    <td class="header-label">Project Name</td>
                    <td class="header-value">${connector.unit.subsystem.project.name}</td>
                </tr>
                <tr>
                    <td class="header-label">Unit ID</td>
                    <td class="header-value">${connector.unit.unitIdCode}</td>
                    <td class="header-label">Number of Pins</td>
                    <td class="header-value">${connector.noOfPins}</td>
                </tr>
                <tr>
                    <td colspan="4" class="freeze-button-cell" rowspan="1">
                        <button type="button" id="freezeBtn">Save</button>
                    </td>
                </tr>
            </table>
        </div>
        
        <!-- EID GRID SECTION -->
        <div class="eid-grid-section">
            <form id="eidForm" method="post" action="/admin/datacard/eid/save">
                <input type="hidden" name="connectorId" value="${connector.id}"/>
                
                <table class="eid-table">
                    <thead>
                        <tr>
                            <th class="pin-number-col">Pin</th>
                            <th class="sig-col">Sig.</th>
                            <th class="amp-col">Amp.</th>
                            <th class="destination-cell">Destination</th>
                            <th class="functional-col">Functional Description</th>
                            <th class="route-col">Route</th>
                            <th class="wire-col">Wire</th>
                            <th class="gauge-col">Gauge</th>
                            <th class="patch-col">Patch 1</th>
                            <th class="patch-col">Patch 2</th>
                            <th class="patch-col">Patch 3</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="pin" items="${pins}" varStatus="status">
                            <tr>
                                <td>
                                    <input type="hidden" name="pins[${status.index}].id" value="${pin.id}"/>
                                    <input type="hidden" name="pins[${status.index}].connector.id" value="${connector.id}"/>
                                    <input type="text" name="pins[${status.index}].pinNumber" value="${pin.pinNumber}" readonly style="background-color: #f0f0f0;"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].signalVal" value="${pin.signalVal}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].amplitude" value="${pin.amplitude}"/>
                                </td>
                                <td class="destination-cell">
                                    <div class="destination-selects">
                                        <select name="pins[${status.index}].destinationConnectorId" 
                                                class="dest-connector-select" 
                                                data-row-index="${status.index}">
                                            <option value="">-- Select Connector --</option>
                                            <c:forEach var="conn" items="${allConnectors}">
                                                <option value="${conn.id}" 
                                                    ${pin.destinationConnectorId == conn.id ? 'selected' : ''}>
                                                    ${conn.connectorCode}
                                                </option>
                                            </c:forEach>
                                        </select>
                                        
                                        <select name="pins[${status.index}].destinationPinId" 
                                                class="dest-pin-select" 
                                                data-selected-pin-id="${pin.destinationPin != null ? pin.destinationPin.id : ''}"
                                                data-row-index="${status.index}">
                                            <option value="">-- Select Pin --</option>
                                            <c:if test="${pin.destinationPin != null}">
                                                <option value="${pin.destinationPin.id}" selected>
                                                    ${pin.destinationPin.pinNumber}
                                                </option>
                                            </c:if>
                                        </select>
                                    </div>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].functionalDescription" value="${pin.functionalDescription}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].route" value="${pin.route}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].wire" value="${pin.wire}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].gauge" value="${pin.gauge}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].patch1" value="${pin.patch1}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].patch2" value="${pin.patch2}"/>
                                </td>
                                <td>
                                    <input type="text" name="pins[${status.index}].patch3" value="${pin.patch3}"/>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </form>
        </div>
    </div>
    
    <script>
        $(document).ready(function() {
            // Handle connector selection change to populate pins
            $('.dest-connector-select').on('change', function() {
                var connectorId = $(this).val();
                var rowIndex = $(this).data('row-index');
                var pinSelect = $('.dest-pin-select[data-row-index="' + rowIndex + '"]');
                var selectedPinId = pinSelect.data('selected-pin-id');
                
                // Clear existing pin options
                pinSelect.html('<option value="">-- Select Pin --</option>');
                
                if (connectorId) {
                    // Fetch pins for the selected connector via AJAX
                    $.ajax({
                        url: '/admin/datacard/api/connectors/' + connectorId + '/pins',
                        method: 'GET',
                        dataType: 'json',
                        success: function(pins) {
                            if (pins && pins.length > 0) {
                                $.each(pins, function(index, pin) {
                                    var option = $('<option></option>')
                                        .val(pin.id)
                                        .text(pin.pinNumber);
                                    if (selectedPinId && String(pin.id) === String(selectedPinId)) {
                                        option.prop('selected', true);
                                    }
                                    pinSelect.append(
                                        option
                                    );
                                });
                            } else {
                                pinSelect.append('<option value="">No pins available</option>');
                            }
                            pinSelect.removeData('selected-pin-id');
                        },
                        error: function(xhr, status, error) {
                            console.error('Failed to fetch pins:', error);
                            alert('Failed to load pins for the selected connector. Please try again.');
                        }
                    });
                }
            });
            
            // Load pins for pre-selected connectors on page load
            $('.dest-connector-select').each(function() {
                var connectorId = $(this).val();
                if (connectorId) {
                    $(this).trigger('change');
                }
            });
            
            // Handle Save button click
            $('#freezeBtn').on('click', function() {
                if (confirm('Are you sure you want to save all changes?')) {
                    $(this).prop('disabled', true).text('Saving...');
                    $('#eidForm').submit();
                }
            });
            
            // Form validation before submit
            $('#eidForm').on('submit', function(e) {
                // Optional: Add any validation logic here
                return true;
            });
        });
    </script>
</body>
</html>
