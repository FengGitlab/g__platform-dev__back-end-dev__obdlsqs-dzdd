package lab.s2jh.orbita.lsqs.dao;

import org.springframework.stereotype.Repository;

import lab.s2jh.orbita.core.dao.mongo.MongoBaseDao;
import lab.s2jh.orbita.lsqs.entity.LayerCategory;

@Repository
public interface LayerCategoryDao extends MongoBaseDao<LayerCategory, String> {

}