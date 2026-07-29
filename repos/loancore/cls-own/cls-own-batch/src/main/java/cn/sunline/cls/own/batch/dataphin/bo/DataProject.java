package cn.sunline.cls.own.batch.dataphin.bo;

import cn.sunline.cls.own.batch.dataphin.enums.DataProjectTypeEnum;

public class DataProject {

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 业务板块id
     */
    private Long bizUnitId;

    /**
     * 项目名称
     */
    private String projectName;

    /**
     * 项目描述
     */
    private String projectDesc;

    /**
     * 项目类型
     */
    private DataProjectTypeEnum projectType;

    /**
     * 环境，PROD/DEV
     */
    private String env;

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getBizUnitId() {
        return bizUnitId;
    }

    public void setBizUnitId(Long bizUnitId) {
        this.bizUnitId = bizUnitId;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectDesc() {
        return projectDesc;
    }

    public void setProjectDesc(String projectDesc) {
        this.projectDesc = projectDesc;
    }

    public DataProjectTypeEnum getProjectType() {
        return projectType;
    }

    public void setProjectType(DataProjectTypeEnum projectType) {
        this.projectType = projectType;
    }

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }
}
