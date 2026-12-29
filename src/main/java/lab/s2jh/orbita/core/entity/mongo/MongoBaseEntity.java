package lab.s2jh.orbita.core.entity.mongo;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Version;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import com.fasterxml.jackson.annotation.JsonView;

import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.util.JsonUtils;
import lab.s2jh.core.web.json.JsonViews;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class MongoBaseEntity implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@JsonView(JsonViews.Public.class)
	private String id;

	@MetaData(value = "乐观锁版本")
	@Version
	@Field(value = "optlock")
	@JsonView(JsonViews.Database.class)
	private Integer version = 0;

	@MetaData(value = "更新时间")
	@JsonView(JsonViews.Admin.class)
	@Field(value = "update_time")
	private Date updateTime = new Date();

	@MetaData(value = "创建时间时间")
	@JsonView(JsonViews.Admin.class)
	@Field(value = "create_time")
	private Date createTime = new Date();

	@JsonView(JsonViews.Admin.class)
	@MetaData(value = "禁用标识", tooltips = "禁用菜单全局不显示")
	@Field(value = "disabled")
	private Boolean disabled = Boolean.FALSE;

	@Override
	public String toString() {
		return JsonUtils.writeValueAsString(this);
	}

}
