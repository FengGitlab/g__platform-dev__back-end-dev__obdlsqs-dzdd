package lab.s2jh.orbita.lsqs.dao;

import org.springframework.stereotype.Repository;

import lab.s2jh.orbita.core.dao.mongo.MongoBaseDao;
import lab.s2jh.orbita.lsqs.entity.StoredImage;

@Repository
public interface StoredImageDao extends MongoBaseDao<StoredImage, String> {

}