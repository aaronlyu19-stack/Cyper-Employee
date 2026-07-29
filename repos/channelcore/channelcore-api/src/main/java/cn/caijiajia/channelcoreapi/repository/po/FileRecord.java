package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageScene;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <pre>
 * 文件记录表
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "file_record")
public class FileRecord {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * 请求流水号
     */
    @Column(name = "request_serial")
    private String requestSerial;
    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;
    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;
    /**
     * 还呗用户uid
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 文件场景
     */
    @Column(name = "file_scene")
    private ImageScene fileScene;
    /**
     * 文件类型
     */
    @Column(name = "file_type")
    private ImageType fileType;
    /**
     * 文件供应商
     */
    @Column(name = "supplier")
    private String supplier;
    /**
     * 文件详细地址
     */
    @Column(name = "file_path")
    private String filePath;
    /**
     * 文件桶名
     */
    @Column(name = "file_bucket_name")
    private String fileBucketName;
    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
