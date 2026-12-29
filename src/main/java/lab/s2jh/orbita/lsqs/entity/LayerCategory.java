package lab.s2jh.orbita.lsqs.entity;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonView;

import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.orbita.core.entity.mongo.MongoBaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MetaData("图层分类")
@Document(collection = "lsqs_layer_category")
@CompoundIndexes({
    @CompoundIndex(name = "index_thematicType", def = "{'thematicType':1}"),
    @CompoundIndex(name = "index_project", def = "{'project':1}")})
public class LayerCategory extends MongoBaseEntity {

	private static final long serialVersionUID = 2653579093354451416L;

	@MetaData(value = "类型", comments = "")
	@JsonView({ JsonViews.Public.class })
	private String thematicType;

	@MetaData(value = "项目", comments = "")
	@JsonView({ JsonViews.Public.class })
	private String project;

	@MetaData(value = "排序号", comments = "")
	@JsonView({ JsonViews.Public.class })
	private Double sort = 100.0;
	
}
