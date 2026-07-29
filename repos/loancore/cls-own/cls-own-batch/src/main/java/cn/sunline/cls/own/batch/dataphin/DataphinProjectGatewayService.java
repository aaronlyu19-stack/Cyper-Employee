package cn.sunline.cls.own.batch.dataphin;



import cn.sunline.cls.own.batch.dataphin.bo.DataProject;

import java.util.List;

public interface DataphinProjectGatewayService {
    /**
     * 根据项目类型查询项目列表
     *
     * @param projectType
     * @return
     */
    List<DataProject> getProject(String projectType);

    /**
     * 查询数仓项目
     *
     * @return
     */
    List<DataProject> listDataProject();

    /**
     * 项目名获取项目
     * @param projectName
     * @return
     */
    DataProject getDateProject(String projectName);

}
