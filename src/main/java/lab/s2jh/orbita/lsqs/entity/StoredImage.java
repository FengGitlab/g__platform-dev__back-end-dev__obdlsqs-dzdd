package lab.s2jh.orbita.lsqs.entity;

import com.fasterxml.jackson.annotation.JsonView;
import lab.s2jh.core.annotation.MetaData;
import lab.s2jh.core.web.json.JsonViews;
import lab.s2jh.orbita.core.entity.mongo.MongoBaseEntity;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.persistence.Transient;

@Getter
@Setter
@MetaData("影像存储")
@Document(collection = "lsqs_stored_image")
@CompoundIndexes(@CompoundIndex(name = "index_layerCategoryId", def = "{'layerCategoryId':1}"))
public class StoredImage extends MongoBaseEntity {

	private static final long serialVersionUID = 4503204160717751957L;

	@MetaData(value = "覆盖位置", comments = "")
	@JsonView({JsonViews.Public.class})
	private String position;

	@MetaData(value = "图例", comments = "")
	@JsonView({JsonViews.Public.class})
	private String legendFile;

	@MetaData(value = "期数", comments = "")
	@JsonView({JsonViews.Public.class})
	private String phase;

	@MetaData(value = "期数排序", comments = "")
	@JsonView({JsonViews.Public.class})
	private Double phaseSort = 100.0;
	
	@MetaData(value = "报告文件", comments = "")
	@JsonView({JsonViews.Public.class})
	private String reportFile;

	@MetaData(value = "图层分类ID", comments = "")
	@JsonView({JsonViews.Public.class})
	private String layerCategoryId;

	@MetaData(value = "GeoServer图层", comments = "")
	@JsonView({JsonViews.Public.class})
	private GeoLayer layer = new GeoLayer();

	@Transient
	private String layerCategory;

	public String getGeoserverLayer() {
		String workspace = this.layer.getWorkspace();
		String layerName = this.layer.getLayerName();
		String fullText = "";
		if (StringUtils.isNotBlank(workspace)) {
			fullText += workspace + ":";
			if (StringUtils.isNotBlank(layerName)) {
				fullText += layerName;
			}
		} else {
			if (StringUtils.isNotBlank(layerName)) {
				fullText += layerName;
			}
		}
		return fullText;
	}

	public void setGeoserverLayer(String layer) {
		if (StringUtils.isNotBlank(layer) && layer.contains(":")) {

			String workspace = layer.split(":")[0];
			String layerName = layer.split(":")[1];

			this.layer.setWorkspace(workspace);
			this.layer.setLayerName(layerName);
		} else {
			this.layer.setWorkspace(null);
			this.layer.setLayerName(layer);
		}
	}

	@Transient
	public String getCenter() {
		return this.layer.getCenter().getX() + ", " + this.layer.getCenter().getY();
	}

	@Transient
	public void setCenter(String center) {
		if (StringUtils.isNotBlank(center) && center.contains(",")) {

			String layerCenterX = center.split(",")[0];
			String layerCenterY = center.split(",")[1];

			double x = StringUtils.isNotBlank(layerCenterX) ? Double.parseDouble(layerCenterX) : 0;
			double y = StringUtils.isNotBlank(layerCenterY) ? Double.parseDouble(layerCenterY) : 0;

			this.layer.setCenter(new Point(x, y));
		} else {
			this.layer.setCenter(new Point(0, 0));
		}
	}

}
