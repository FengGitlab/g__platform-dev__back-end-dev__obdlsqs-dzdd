<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<div class="row search-form-default">
    <div class="col-md-12">
        <form method="get" class="form-inline form-validation form-search form-search-init control-label-sm"
              data-grid-search="#grid-lsqs-stored-image-index">
            <div class="form-group">
                <div class="controls controls-clearfix">
                    <input type="text" name="search['CN_']" class="form-control input-xlarge" placeholder="...">
                </div>
            </div>
            <div class="form-group search-group-btn">
                <button class="btn green" type="submmit">
                    <i class="m-icon-swapright m-icon-white"></i>
                    &nbsp; 查&nbsp;询
                </button>
                <button class="btn default" type="reset">
                    <i class="fa fa-undo"></i>
                    &nbsp; 重&nbsp;置
                </button>
            </div>
        </form>
    </div>
</div>
<div class="row">
    <div class="col-md-12">
        <table id="grid-lsqs-stored-image-index"></table>
    </div>
</div>

<script type="text/javascript">
    $(function () {
        $("#grid-lsqs-stored-image-index").data("gridOptions", {
            url: WEB_ROOT + '/admin/lsqs/stored-image/list',
            colModel: [{
                label: '流水号',
                name: 'id',
                hidden: true
            }, {
                label: '分类ID',
                name: 'layerCategoryId',
                width: 150,
                align: 'center'
            }, {
                label: '分类名称',
                name: 'layerCategory',
                width: 150,
                align: 'center'
            }, {
                label: '存储名',
                name: 'dataName',
                width: 150,
                align: 'center'
            }, {
                label: '覆盖位置',
                name: 'position',
                width: 150,
                align: 'center'
            }, {
                label: '期数',
                name: 'phase',
                width: 150,
                align: 'center'
            }, {
                label: '期数排序',
                name: 'phaseSort',
                width: 150,
                align: 'center'
            }, {
                label: '图层',
                name: 'geoserverLayer',
                width: 150,
                align: 'center'
            }, {
                label: '更新时间',
                name: 'updateTime',
                width: 150,
                align: 'center'
            }, {
                label: '禁用标识',
                name: 'disabled',
                formatter: 'checkbox'
            }],
            editurl: WEB_ROOT + '/admin/lsqs/stored-image/edit',
            editrulesurl: WEB_ROOT + '/admin/util/validate?clazz=${clazz}',
            delurl: WEB_ROOT + '/admin/lsqs/stored-image/delete',
            fullediturl: WEB_ROOT + '/admin/lsqs/stored-image/edit'
        });
    });
</script>
</body>
</html>
