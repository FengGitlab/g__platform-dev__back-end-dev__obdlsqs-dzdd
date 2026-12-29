<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<form:form class="form-horizontal form-bordered form-label-stripped form-validation"
           action="${ctx}/admin/lsqs/stored-image/edit" method="post" modelAttribute="entity"
           data-editrulesurl="${ctx}/admin/util/validate?clazz=${clazz}">
    <form:hidden path="id"/>
    <form:hidden path="version"/>
    <div class="form-actions">

        <button class="btn blue" type="submit" data-grid-reload="#grid-lsqs-stored-image-index">
            <i class="fa fa-check"></i>
            保存
        </button>
        <button class="btn green" type="submit" data-grid-reload="#grid-lsqs-stored-image-index"
                data-post-dismiss="modal">保存并关闭
        </button>
        <button class="btn default" type="button" data-dismiss="modal">取消</button>
    </div>
    <div class="form-body">
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">图层分类</label>
                    <div class="controls">
                        <form:input type="hidden" id="layerCategoryId" path="layerCategoryId" class="form-control"/>
                        <div class="dropdown">
                            <button id="dLabel" data-toggle="dropdown" class="form-control" href="javascript:;"
                                    style="padding: 0 10px;">
                                <label id="layerCategoryProject"
                                       style="float: left; margin-top: 4px;">${layerCategoryProject}</label>
                                <label class="caret" style="float: right; margin-top: 12px;"></label>
                            </button>
                            <ul class="dropdown-menu multi-level" role="menu" aria-labelledby="dropdownMenu">
                                <c:forEach items="${layerCategories}" var="item">
                                    <li class="dropdown-submenu">
                                        <a tabindex="-1" href="javascript:;" style="padding-right: 20px">${item.key}</a>
                                        <ul class="dropdown-menu">
                                            <c:forEach items="${item.value}" var="item">
                                                <li>
                                                    <a tabindex="-1"
                                                       href="javascript: $('#layerCategoryId').val('${item.id}');$('#layerCategoryProject').html('${item.project}');"
                                                       onclick="" style="padding-right: 20px">${item.project}</a>
                                                </li>
                                            </c:forEach>
                                        </ul>
                                    </li>
                                </c:forEach>
                            </ul>
                        </div>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">覆盖位置</label>
                    <div class="controls">
                        <form:input path="position" class="form-control"/>
                    </div>
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">期数</label>
                    <div class="controls">
                        <form:input path="phase" class="form-control"/>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">报告文件</label>
                    <div class="controls">
                        <form:input path="reportFile" class="form-control" data-upload="single-file"/>
                    </div>
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">期数排序</label>
                    <div class="controls">
                        <form:input path="phaseSort" class="form-control"/>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">图例</label>
                    <div class="controls">
                        <form:input path="legendFile" class="form-control" data-upload="single-file"/>
                    </div>
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">禁用标识</label>
                    <div class="controls">
                        <form:radiobuttons path="disabled" items="${applicationScope.cons.booleanLabelMap}"/>
                    </div>
                </div>
            </div>
        </div>
        <hr style="margin-bottom: 0"/>
        <div class="row" style="text-align: center;font-size: 18px;line-height: 48px">GeoServer图层</div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">工作区:图层</label>
                    <div class="controls">
                        <form:input path="geoserverLayer" class="form-control"/>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">中心点</label>
                    <div class="controls">
                        <form:input path="center" class="form-control"/>
                    </div>
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">SRS</label>
                    <div class="controls">
                        <form:input path="layer.srs" class="form-control"/>
                    </div>
                </div>
            </div>
            <div class="col-md-6">
                <div class="form-group">
                    <label class="control-label">文件类型</label>
                    <div class="controls">
                            <%--<form:input path="layer.fileType" class="form-control" />--%>
                        <form:select path="layer.fileType" items="${fileTypes}"/>
                    </div>
                </div>
            </div>
        </div>
        <div class="row">
            <div class="col-md-12">
                <div class="form-group">
                    <label class="control-label">DBF表头映射</label>
                    <input type="hidden" name="dbfHeaderMappings">
                    <div class="controls" id="div-mapping">
                        <button class="btn green" id="btn-add-mapping">新增</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script type="application/javascript">
        $("#btn-add-mapping").click(function () {
            var mappingHtml = "<div class='mapping-row' style='margin-top: 6px'>" +
                "<input class='form-control input-dbf-header' style='display: inline-block; width: 20%; margin-right: 6px' placeholder='DBF表头'>" +
                "<input class='form-control input-replace-header' style='display: inline-block; width: 20%; margin-right: 6px'  placeholder='替换表头'>" +
                "<input class='btn red btn-remove-mapping' type='button' value='删除'>" +
                "</div>";
            $(this).parent().append(mappingHtml);

            $(".btn-remove-mapping").off("click").click(function () {
                $(this).parent().remove();
            });
        });

        $(".form-actions button[type='submit']").click(function (e) {
            var headerMaps = [];
            var alertText;
            $(".mapping-row").each(function (index, row) {
                var dbfHeader = $(row).find(".input-dbf-header").val();
                var replaceHeader = $(row).find(".input-replace-header").val();
                if (!dbfHeader) {
                    alertText = "DBF表头不能为空！";
                    return;
                }
                if (!replaceHeader) {
                    alertText = "替换表头不能为空！";
                    return;
                }
                var map = {};
                map["dbf"] = dbfHeader;
                map["replace"] = replaceHeader;
                headerMaps.push(map);
            });
            if (alertText) {
                alert(alertText);
                e.stopPropagation();
                e.preventDefault();
            } else {
                $("input[name='dbfHeaderMappings']").val(JSON.stringify(headerMaps));
            }
        });

        var dbfHeaderMappings = "${entity.layer.dbfHeaderMappings}".replace(/[\[\] ]/g, "");
        if (dbfHeaderMappings) {
            for(var group of dbfHeaderMappings.split("},{")) {
                group = group.replace(/[{}]/g, "");
                var dbfHeader;
                var replaceHeader;
                var key1 = group.split(",")[0].split("=")[0].trim();
                var key2 = group.split(",")[1].split("=")[0].trim();
                if (key1 === "replace") {
                    replaceHeader = group.split(",")[0].split("=")[1].trim();
                } else if (key1 === "dbf") {
                    dbfHeader = group.split(",")[0].split("=")[1].trim();
                }
                if (key2 === "replace") {
                    replaceHeader = group.split(",")[1].split("=")[1].trim();
                } else if (key2 === "dbf") {
                    dbfHeader = group.split(",")[1].split("=")[1].trim();
                }
                var mappingHtml = "<div class='mapping-row' style='margin-top: 6px'>" +
                    "<input class='form-control input-dbf-header' value='" + dbfHeader + "' style='display: inline-block; width: 20%; margin-right: 6px' placeholder='DBF表头'>" +
                    "<input class='form-control input-replace-header' value='" + replaceHeader + "'  style='display: inline-block; width: 20%; margin-right: 6px'  placeholder='替换表头'>" +
                    "<input class='btn red btn-remove-mapping' type='button' value='删除'>" +
                    "</div>";
                $("#div-mapping").append(mappingHtml);
                $(".btn-remove-mapping").off("click").click(function () {
                    $(this).parent().remove();
                });
            }
        }
    </script>
    <div class="form-actions right">
        <button class="btn blue" type="submit" data-grid-reload="#grid-lsqs-stored-image-index">
            <i class="fa fa-check"></i>
            保存
        </button>
        <button class="btn green" type="submit" data-grid-reload="#grid-lsqs-stored-image-index"
                data-post-dismiss="modal">保存并关闭
        </button>
        <button class="btn default" type="button" data-dismiss="modal">取消</button>
    </div>
</form:form>
</body>
</html>