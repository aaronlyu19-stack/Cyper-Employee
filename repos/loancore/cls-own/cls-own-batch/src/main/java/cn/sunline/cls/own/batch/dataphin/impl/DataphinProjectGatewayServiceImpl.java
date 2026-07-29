package cn.sunline.cls.own.batch.dataphin.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.cls.base.facility.util.BeanCopyUtil;
import cn.sunline.cls.own.batch.dataphin.DataphinProjectGatewayService;
import cn.sunline.cls.own.batch.dataphin.bo.DataProject;
import cn.sunline.cls.own.batch.dataphin.enums.DataProjectTypeEnum;
import cn.sunline.cls.own.batch.dataphin.enums.DPResultCodeEnum;
import com.aliyuncs.dataphin.DataphinAcsClient;
import com.aliyuncs.dataphin.model.v20200830.project.ListProjectByProjectTypeRequest;
import com.aliyuncs.dataphin.model.v20200830.project.ListProjectByProjectTypeResponse;
import com.aliyuncs.exceptions.ClientException;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @author moruihai
 */
@Service
public class DataphinProjectGatewayServiceImpl implements DataphinProjectGatewayService {

    private Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private DataphinAcsClient dataphinAcsClient;


    @Autowired
    @Qualifier("commonTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;


    @Override
    public List<DataProject> getProject(String projectType) {
        ListProjectByProjectTypeRequest request = new ListProjectByProjectTypeRequest();
        request.setProjectType(projectType);
        ListProjectByProjectTypeResponse response = null;
        try {
            response = this.dataphinAcsClient.getAcsResponse(request);
        } catch (ClientException e) {
            throw new CjjServerException(DPResultCodeEnum.DATA_PROJECT_QUERY_ERROR.getCode(), String.format(DPResultCodeEnum.DATA_PROJECT_QUERY_ERROR.getMsg(), projectType), e);
        }
        if (Objects.isNull(response) || CollectionUtils.isEmpty(response.getData())) {
            return Lists.newArrayList();
        }
        return response.getData().stream().map(item -> {
            DataProject dataProject = BeanCopyUtil.depthCopy(item, DataProject.class);
            dataProject.setProjectName(item.getName());
            dataProject.setProjectDesc(item.getDes());
            return dataProject;
        }).collect(toList());
    }

    
    @Override
    public List<DataProject> listDataProject() {
        List<CompletableFuture<List<DataProject>>> projects = Arrays.stream(DataProjectTypeEnum.values())
                .map(projectType -> CompletableFuture.supplyAsync(() -> this.getProject(projectType.name()), this.threadPoolTaskExecutor))
                .collect(Collectors.toList());
        return CompletableFuture.allOf(projects.toArray(new CompletableFuture[0]))
                .thenApply(e -> projects.stream().map(CompletableFuture::join).collect(toList()))
                .join().stream().filter(CollectionUtils::isNotEmpty)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    @Override
    public DataProject getDateProject(String projectName) {
        List<DataProject> projectList = this.listDataProject();
        DataProject project = projectList.stream().filter(item -> StringUtils.equals(item.getProjectName(), projectName)).findFirst().orElse(null);
        return project;
    }
}
