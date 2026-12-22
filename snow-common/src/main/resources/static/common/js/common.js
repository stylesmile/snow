// layui 2.x 只导出 layui.layer，不挂全局 layer；补齐别名以兼容旧模板代码
if (typeof window.layui !== 'undefined' && !window.layer) {
    window.layer = window.layui.layer;
}

function openDialog(title, contentOrUrl) {
    Common.layer().open({
        title: title
        , content: contentOrUrl
    });
}

var Common = {
    ctxPath: "",
    version: "",
    layer: function () {
        return window.layer || (window.layui && window.layui.layer);
    },
    parentLayer: function () {
        return (parent.layui && parent.layui.layer) || parent.layer || Common.layer();
    },
    isSuccess: function (rsp) {
        return rsp && String(rsp.code) === "200";
    },
    log: function (info) {
        console.log(info);
    },
    alert: function (info, iconIndex) {
        Common.parentLayer().msg(info, {
            icon: iconIndex
        });
    },
    info: function (info) {
        Common.alert(info, 0);
    },
    success: function (info) {
        Common.alert(info, 1);
    },
    error: function (info) {
        Common.alert(info, 2);
    },
    deleteData: function (url, paras, nextUrl) {
        Common.openConfirm("确认要删除这条数据?", function () {
            $.ajax({
                url: Common.ctxPath + url,
                type: "POST",
                data: paras,
                success: function (rsp) {
                    if (Common.isSuccess(rsp)) {
                        //成功
                        Common.info("删除成功");
                        if(nextUrl){
                            window.location.href = nextUrl;
                        }else {
                            window.location.reload();
                        }
                    } else {
                        Common.error(rsp.msg);
                    }
                },
                error: function (rsp) {
                    var msg = rsp && rsp.responseJSON && rsp.responseJSON.msg;
                    Common.error(msg || "请求失败");
                }
            })
        })
    },
    deleteBatch: function (url, ids, idKey, done) {
        if (!ids || !ids.length) {
            Common.info("请选中至少一条记录");
            return;
        }
        Common.openConfirm("确认要删除选中的 " + ids.length + " 条数据?", function () {
            var index = 0;
            function deleteNext() {
                if (index >= ids.length) {
                    Common.info("删除成功");
                    if (typeof done === 'function') {
                        done();
                    } else {
                        window.location.reload();
                    }
                    return;
                }
                var paras = {};
                paras[idKey || 'id'] = ids[index++];
                $.ajax({
                    url: Common.ctxPath + url,
                    type: "POST",
                    data: paras,
                    success: function (rsp) {
                        if (Common.isSuccess(rsp)) {
                            deleteNext();
                        } else {
                            Common.error(rsp.msg);
                        }
                    },
                    error: function (rsp) {
                        var msg = rsp && rsp.responseJSON && rsp.responseJSON.msg;
                        Common.error(msg || "请求失败");
                    }
                });
            }
            deleteNext();
        })
    },
    getOneFromTable: function (layuiTable, tableId) {
        var checkStatus = layuiTable.checkStatus(tableId)
            , data = checkStatus.data;
        if (data.length == 0) {
            Common.info("请选中一条记录");
        } else if (data.length > 1) {
            Common.info("只能选中一条记录")
        } else {
            return data[0];
        }
    },
    addOrUpdateData: function (url, form, btn) {
        $(btn).click(function () {
            $.ajax({
                url: url,
                type: 'POST',
                data: $(form).serializeJson(),
                success(data) {
                    if (Common.isSuccess(data)) {
                        Common.layer().msg(data.msg);
                        Common.closeFrame();
                        parent.location.reload();
                    } else {
                        Common.layer().msg(data.msg);
                    }
                },
                error: function (rsp) {
                    Common.error(rsp && rsp.responseJSON && rsp.responseJSON.msg || "请求失败");
                }
            })
        });
    },
    updateData: function (url, form, btn) {
        Common.addOrUpdateData(url, form, btn);
    },
    getMoreDataFromTable: function (layuiTable, tableId) {
        var checkStatus = layuiTable.checkStatus(tableId)
            , data = checkStatus.data;
        if (data.length == 0) {
            Common.info("请选中记录");
        } else {
            return data;
        }
    }

    ,
    openDlg: function (url, title) {
        var index = Common.layer().open({
            type: 2,
            content: Common.ctxPath + url,
            title: title,
            maxmin: false
        });
        Common.layer().full(index);
    }
    ,
    topOpenDlg: function (url, title, width, height) {
        if (!width) {
            width = '100%';
        }
        if (!height) {
            height = '100%';
        }
        var index = Common.layer().open({
            type: 2,
            content: Common.ctxPath + url,
            title: title,
            area: [width, height],
            maxmin: false
        });
    }
    ,
    openConfirm: function (content, callback, callBackNo) {
        var index = Common.layer().confirm(content, {
            btn: ['确认', '取消'] //按钮
        }, function () {
            if (callback != null) {
                callback();
            }
            Common.layer().close(index);
        }, function () {
            if (callBackNo != null) {
                callBackNo()
            }
            Common.layer().close(index);
        });

    }
    ,
    openPrompt: function (title, defaultValue, callback) {
        Common.layer().prompt({title: title, formType: 0, value: defaultValue}, function (value, index, elem) {
            Common.layer().close(index);
            callback(value);
        });
    },
    //获取table选中的属性
    concatBatchId: function (data, idField) {
        var ids = ""
        var name = idField == null ? "id" : idField;
        for (var i = 0; i < data.length; i++) {
            var item = data[i];
            ids = ids + item[name];
            if (i != data.length - 1) {
                ids = ids + ","
            }
        }
        return ids;
    }
    ,
    sessionTimeoutRegistry: function () {
        $.ajaxSetup({
            contentType: "application/x-www-form-urlencoded;charset=utf-8",
            complete: function (XMLHttpRequest, textStatus) {
                //通过XMLHttpRequest取得响应头，sessionstatus，
                var sessionstatus = XMLHttpRequest.getResponseHeader("sessionstatus");
                if (sessionstatus == "timeout") {
                    //如果超时就处理 ，指定要跳转的页面
                    window.location = Common.ctxPath + "/login.html";
                }
            }
        });
    }
    ,
    initValidator: function (formId, fields) {
        // 项目未引入 bootstrapValidator，仅保留兼容入口避免脚本报错
        if ($.fn.bootstrapValidator) {
            $('#' + formId).bootstrapValidator({
                feedbackIcons: {
                    valid: 'glyphicon glyphicon-ok',
                    invalid: 'glyphicon glyphicon-remove',
                    validating: 'glyphicon glyphicon-refresh'
                },
                fields: fields,
                live: 'enabled',
                message: '该字段不能为空'
            });
        }
    }
    ,
    getDate: function (date, pattern) {
        if (date == null || date == '') {
            return "";
        } else {
            var d = new Date(date);
            if (isNaN(d.getTime())) {
                return String(date).substring(0, 10);
            }
            var pad = function (n) { return n < 10 ? '0' + n : '' + n; };
            var formatted = d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
                + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds());
            return pattern ? formatted.substring(0, Math.min(pattern.length, formatted.length)) : formatted.substring(0, 10);
        }
    }
    ,
    closeFrame: function () {
        var index = Common.parentLayer().getFrameIndex(window.name); // 先得到当前iframe层的索引
        Common.parentLayer().close(index); // 再执行关闭
    }
    ,
    post: function (url, paras, next) {
        $.ajax({
            url: Common.ctxPath + url,
            type: "POST",
            data: paras,
            success: function (rsp) {
                if (!Common.isSuccess(rsp)) {
                    Common.error(rsp.msg);

                } else {
                    //成功
                    if (next != null) {
                        next(rsp.data);
                    } else {
                        Common.success(rsp.msg);
                    }
                }
            },
            error: function (rsp) {
                Common.error(rsp && rsp.responseJSON && rsp.responseJSON.msg || "请求失败");
            }
        })
    },
    dataReload: function () {
        if (parent.window.dataReload) {
            parent.window.dataReload();
        } else {
            parent.window.location.reload(); //刷新
        }
    }
}
