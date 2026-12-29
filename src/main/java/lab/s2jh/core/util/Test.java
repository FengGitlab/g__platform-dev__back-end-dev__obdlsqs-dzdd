package lab.s2jh.core.util;

import java.net.MalformedURLException;

import it.geosolutions.geoserver.rest.GeoServerRESTReader;
import it.geosolutions.geoserver.rest.decoder.RESTCoverage;
import it.geosolutions.geoserver.rest.decoder.RESTLayer;

public class Test {
	public static void main(String[] args) throws MalformedURLException {
		String serverUrl = "http://obd.myorbita.net:5018/geoserver";
		String username = "admin";
		String password = "geoserver";
		String workspace = "lsqs";
		String layerName = "water";

		//	 GeoServerRESTReader reader = getReader(serverUrl, username, password);
		GeoServerRESTReader reader = new GeoServerRESTReader(serverUrl, username, password);
		RESTCoverage coverage = reader.getCoverage(workspace, layerName, layerName);
		System.err.println(coverage.getSRS());
		RESTLayer layer = reader.getLayer(workspace, layerName);
		System.err.println(reader.getResource(layer).getCRS());
	}
}
