package com.stylesmile.modules.system.entity;

/**
 * @author chenye
 * @date 2018/12/10
 */
public class SysDepart {
    /**
     * 主键
     */
    private Integer id;
    /**
     * 父级id
     */
    private Integer parentId;
    /**
     * 名称
     */
    private String name;
    /**
     * 编号
     */
    private String code;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 部门级别
     */
    private Integer level;
    /**
     * 删除标记：0 正常，1 已删除
     */
    private Integer delFlag;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getParentId() {
        return parentId;
    }

    public void setParentId(Integer parentId) {
        this.parentId = parentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public SysDepart(Integer id, Integer parentId, String name, String code, Integer sort) {
        this.id = id;
        this.parentId = parentId;
        this.name = name;
        this.code = code;
        this.sort = sort;
    }

    public SysDepart() {
    }
}
