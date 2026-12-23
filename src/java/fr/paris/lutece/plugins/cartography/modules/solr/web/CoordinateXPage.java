/*
 * Copyright (c) 2002-2023, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.cartography.modules.solr.web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.carto.business.Coordonnee;
import fr.paris.lutece.plugins.carto.business.CoordonneeHome;
import fr.paris.lutece.plugins.carto.business.DataLayer;
import fr.paris.lutece.plugins.carto.business.DataLayerHome;
import fr.paris.lutece.plugins.carto.business.DataLayerMapTemplate;
import fr.paris.lutece.plugins.carto.business.DataLayerType;
import fr.paris.lutece.plugins.carto.business.DataLayerTypeHome;
import fr.paris.lutece.plugins.carto.business.MapTemplate;
import fr.paris.lutece.plugins.carto.business.MapTemplateHome;
import fr.paris.lutece.plugins.cartography.modules.solr.service.CartographyService;
import fr.paris.lutece.plugins.leaflet.business.GeolocItem;
import fr.paris.lutece.plugins.leaflet.business.GeolocItemPolygon;
import fr.paris.lutece.plugins.leaflet.service.IconService;
import fr.paris.lutece.plugins.search.solr.business.SolrSearchResult;
import fr.paris.lutece.plugins.search.solr.indexer.SolrItem;
import fr.paris.lutece.portal.service.message.SiteMessage;
import fr.paris.lutece.portal.service.message.SiteMessageException;
import fr.paris.lutece.portal.service.message.SiteMessageService;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.util.mvc.commons.annotations.Action;
import fr.paris.lutece.portal.util.mvc.commons.annotations.View;
import fr.paris.lutece.portal.util.mvc.xpage.MVCApplication;
import fr.paris.lutece.portal.util.mvc.xpage.annotations.Controller;
import fr.paris.lutece.portal.web.constants.Messages;
import fr.paris.lutece.portal.web.xpages.XPage;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

/**
 * This class provides the user interface to manage Coordonnee xpages ( manage, create, modify, remove )
 */
@SessionScoped
@Named( "cartography-solr.xpage.coordinate" )
@Controller( xpageName = "coordinate", pageTitleI18nKey = "carto.xpage.coordonnee.pageTitle", pagePathI18nKey = "carto.xpage.coordonnee.pagePathLabel", securityTokenEnabled = true )
public class CoordinateXPage extends MVCApplication
{
    // Templates
    private static final String TEMPLATE_SHOW_MAP_COORDINATE = "/skin/plugins/carto/show_map_coordinate.html";

    // Parameters
    private static final String PARAMETER_ID_DATA_LAYER = "iddatalayer";
    private static final String PARAMETER_SOLR_GEOJSON = "DataLayer_text";
    private static final String PARAMETER_ID_MAP = "idMap";

    // Markers
    private static final String MARK_COORDONNEE_LIST = "coordonnee_list";

    // Views
    private static final String VIEW_MANAGE_COORDONNEES = "manageCoordonnees";

    // Actions
    private static final String ACTION_CREATE_COORDONNEE = "createCoordonnee";
    private static final String ACTION_LOAD_MAP = "loadMap";

    private static final String MARK_POINTS = "points";
    private static final String MARK_POINTS_GEOJSON = "geojson";
    private static final String MARK_POINTS_ID = "id";
    private static final String MARK_POINTS_FIELDCODE = "code";
    private static final String MARK_POINTS_TYPE = "type";
    private static final String MARK_DATA_LAYER_TITLE = "data_layer_title";
    private static final String MARK_DATA_LAYER = "data_layer";
    private static final String MARK_LAYER_EDITABLE = "data_layer_editable";
    private static final String MARK_MAP = "mapLoaded";
    private static final String MARK_LAYER_PROPERTIES = "layer_properties";
    private static final String MARK_LAYER_TYPE = "layer_type";
    private static final String MARK_LIST_MAP = "list_map";
    private static final String MARK_BASEMAP = "basemap";

    // Session variable to store working values
    private int _idMap = 0;

    /**
     * return the form to manage coordonnees
     * 
     * @param request
     *            The Http request
     * @return the html code of the list of coordonnees
     */
    @View( value = VIEW_MANAGE_COORDONNEES, defaultView = true, securityTokenAction = ACTION_CREATE_COORDONNEE )
    public XPage getManageCoordonnees( HttpServletRequest request )
    {
        Map<String, Object> model = getModel( );
        model.put( MARK_LIST_MAP, MapTemplateHome.getMapTemplatesReferenceList( ) );
        
		if (request.getParameter(PARAMETER_ID_MAP) != null) {
			_idMap = Integer.parseInt(request.getParameter(PARAMETER_ID_MAP));
		}
        
        if ( _idMap != 0 )
        {
            // Charger map
            MapTemplate map = MapTemplateHome.findByPrimaryKey( _idMap ).get( );
            // List<Coordonnee> listCoordonnees = CoordonneeHome.getCoordonneesList( );

            CartographyService.loadMapAndPoints( map, model, null );
        }
        return getXPage( TEMPLATE_SHOW_MAP_COORDINATE, getLocale( request ), model );
    }

    /**
     * Returns a model with points data from a geoloc search
     * 
     * @param listResultsGeoloc
     *            the result of a search
     * @return the model
     */
    private static List<HashMap<String, Object>> getGeolocModel( List<SolrSearchResult> listResultsGeoloc )
    {
        List<HashMap<String, Object>> points = new ArrayList<>( listResultsGeoloc.size( ) );
        Map<String, String> iconKeysCache = new HashMap<>( );

        for ( SolrSearchResult result : listResultsGeoloc )
        {
            Map<String, Object> dynamicFields = result.getDynamicFields( );

            for ( Entry<String, Object> entry : dynamicFields.entrySet( ) )
            {
                if ( !entry.getKey( ).endsWith( SolrItem.DYNAMIC_GEOJSON_FIELD_SUFFIX ) )
                {
                    continue;
                }
                HashMap<String, Object> h = new HashMap<>( );
                String strJson = (String) entry.getValue( );
                GeolocItem geolocItem = null;

                try
                {
                    geolocItem = GeolocItem.fromJSON( strJson );
                }
                catch( IOException e )
                {
                    AppLogService.error( "SolrSearchApp: error parsing geoloc JSON: " + strJson + ", exception " + e );
                }

                // if ( geolocItem != null && geolocItem.getTypegeometry( ).equals( GeolocItem.VALUE_GEOMETRY_TYPE ) )
                if ( geolocItem != null )
                {
                    String strType = result.getId( ).substring( result.getId( ).lastIndexOf( '_' ) + 1 );
                    String strIcon;

                    if ( iconKeysCache.containsKey( geolocItem.getIcon( ) ) )
                    {
                        strIcon = iconKeysCache.get( geolocItem.getIcon( ) );
                    }
                    else
                    {
                        strIcon = IconService.getIcon( strType, geolocItem.getIcon( ) );
                        iconKeysCache.put( geolocItem.getIcon( ), strIcon );
                    }

                    geolocItem.setIcon( strIcon );
                    h.put( MARK_POINTS_GEOJSON, geolocItem.toJSON( ) );
                    h.put( MARK_POINTS_ID, result.getId( ).substring( result.getId( ).indexOf( '_' ) + 1, result.getId( ).lastIndexOf( '_' ) ) );
                    h.put( MARK_POINTS_FIELDCODE, entry.getKey( ).substring( 0, entry.getKey( ).lastIndexOf( '_' ) ) );
                    h.put( MARK_POINTS_TYPE, strType );
                    h.put( MARK_LAYER_PROPERTIES, iconKeysCache );
                    points.add( h );
                }
            }
        }
        return points;
    }

    /**
     * Returns a model with points data from a geoloc search
     * 
     * @param listResultsGeoloc
     *            the result of a search
     * @return the model
     */
    private static List<HashMap<String, Object>> getGeolocModel( List<SolrSearchResult> listResultsGeoloc, DataLayer datalayer,
            DataLayerMapTemplate dataLayerMapTemplate )
    {
        List<HashMap<String, Object>> points = new ArrayList<>( listResultsGeoloc.size( ) );
        Map<String, String> iconKeysCache = new HashMap<>( );

        for ( SolrSearchResult result : listResultsGeoloc )
        {
            Map<String, Object> dynamicFields = result.getDynamicFields( );

            for ( Entry<String, Object> entry : dynamicFields.entrySet( ) )
            {
                if ( !entry.getKey( ).endsWith( SolrItem.DYNAMIC_GEOJSON_FIELD_SUFFIX ) )
                {
                    continue;
                }
                HashMap<String, Object> h = new HashMap<>( );
                String strJson = (String) entry.getValue( );

                // if ( geolocItem != null && geolocItem.getTypegeometry( ).equals( GeolocItem.VALUE_GEOMETRY_TYPE ) )
                if ( strJson != null )
                {
                    // geolocItem.setIcon( strIcon );
                    h.put( MARK_POINTS_GEOJSON, strJson );
                    h.put( MARK_POINTS_ID, result.getId( ).substring( result.getId( ).indexOf( '_' ) + 1, result.getId( ).lastIndexOf( '_' ) ) );
                    h.put( MARK_POINTS_FIELDCODE, entry.getKey( ).substring( 0, entry.getKey( ).lastIndexOf( '_' ) ) );
                    // h.put( MARK_POINTS_TYPE, strType );
                    h.put( MARK_DATA_LAYER_TITLE, datalayer.getTitle( ) );
                    // h.put( MARK_DATA_LAYER, datalayer );
                    h.put( MARK_LAYER_PROPERTIES, dataLayerMapTemplate );
                    DataLayerType dataLayerType = DataLayerTypeHome.findByPrimaryKey( dataLayerMapTemplate.getLayerType( ) ).get( );
                    h.put( MARK_LAYER_TYPE, dataLayerType );
                    points.add( h );
                }
            }
        }
        return points;
    }

    /**
     * Process the data capture form of a new coordonnee
     *
     * @param request
     *            The Http Request
     * @return The Jsp URL of the process result
     * @throws SiteMessageException
     *             if the data layer cannot be edited by the users
     */
    @Action( ACTION_CREATE_COORDONNEE )
    public XPage doCreateCoordonnee( HttpServletRequest request ) throws SiteMessageException
    {
        // The page only proposes the editable layer of the map: the layer of the request is checked again
        DataLayer datalayer = DataLayerHome.findByPrimaryKey( NumberUtils.toInt( request.getParameter( PARAMETER_ID_DATA_LAYER ) ) ).orElse( null );

        if ( datalayer == null || !CartographyService.isEditable( datalayer ) )
        {
            SiteMessageService.setMessage( request, Messages.USER_ACCESS_DENIED, SiteMessage.TYPE_STOP );
        }

        List<Coordonnee> listCreated = new ArrayList<>( );

        // Point
        if ( request.getParameter( "coordinate_x" ) != null && !request.getParameter( "coordinate_x" ).isEmpty( )
                && request.getParameter( "coordinate_y" ) != null && !request.getParameter( "coordinate_y" ).isEmpty( ) )
        {
            double x = Double.valueOf( request.getParameter( "coordinate_x" ) );
            double y = Double.valueOf( request.getParameter( "coordinate_y" ) );

            String adresse = "";

            Coordonnee coord = new Coordonnee( );
            coord.setAdresse( "" );
            coord.setCoordonneeX( x );
            coord.setCoordonneeY( y );

            GeolocItem geolocItem = new GeolocItem( );
            HashMap<String, Object> properties = new HashMap<>( );
            properties.put( GeolocItem.PATH_PROPERTIES_ADDRESS, adresse );

            HashMap<String, Object> geometry = new HashMap<>( );
            geometry.put( GeolocItem.PATH_GEOMETRY_COORDINATES, Arrays.asList( x, y ) );
            geometry.put( GeolocItem.PATH_GEOMETRY_TYPE, GeolocItem.VALUE_GEOMETRY_TYPE );
            geolocItem.setGeometry( geometry );
            geolocItem.setProperties( properties );

            coord.setGeoJson( geolocItem.toJSON( ) );
            coord.setDataLayer( datalayer );
            listCreated.add( CoordonneeHome.create( coord ) );
        }

        // Polygon
        String coordPolygon = request.getParameter( "coordinate_polygon" );
        if ( coordPolygon != null && !coordPolygon.isEmpty( ) )
        {
            listCreated.add( createCoordinate( coordPolygon, GeolocItem.VALUE_GEOMETRY_TYPE_POLYGON, datalayer ) );
        }

        // Polyline
        String coordPolyline = request.getParameter( "coordinate_polyline" );
        if ( coordPolyline != null && !coordPolyline.isEmpty( ) )
        {
            listCreated.add( createCoordinate( coordPolyline, GeolocItem.VALUE_GEOMETRY_TYPE_POLYLINE, datalayer ) );
        }

        CartographyService.index( listCreated );

        return redirectView( request, VIEW_MANAGE_COORDONNEES );
    }

    private static Coordonnee createCoordinate( String coordinate, String strTypeGeometry, DataLayer datalayer )
    {
        String [ ] lstCoordPolygon = coordinate.split( ";" );

        GeolocItemPolygon geoPolygon = new GeolocItemPolygon( );
        List<List<Double>> polygonLonLoat = new ArrayList<>( );
        List<List<List<Double>>> polygonCoord = new ArrayList<>( );
        HashMap<String, Object> geometryPolygon = new HashMap<>( );

        for ( String coordPolygonXY : lstCoordPolygon )
        {
            String [ ] coordPolygonXY2 = coordPolygonXY.split( "," );
            double polygonx = Double.valueOf( coordPolygonXY2 [0] );
            double polygony = Double.valueOf( coordPolygonXY2 [1] );
            polygonLonLoat.add( Arrays.asList( polygonx, polygony ) );
        }
        // End polygon with first coordinate for polygon
        if ( strTypeGeometry.equals( GeolocItemPolygon.VALUE_GEOMETRY_TYPE_POLYGON ) )
        {
            String [ ] coordPolygonXY2 = lstCoordPolygon [0].split( "," );
            double polygonx = Double.valueOf( coordPolygonXY2 [0] );
            double polygony = Double.valueOf( coordPolygonXY2 [1] );
            polygonLonLoat.add( Arrays.asList( polygonx, polygony ) );
            polygonCoord.add( polygonLonLoat );
            geometryPolygon.put( GeolocItem.PATH_GEOMETRY_COORDINATES, polygonCoord );
        }
        else
            if ( strTypeGeometry.equals( GeolocItemPolygon.VALUE_GEOMETRY_TYPE_POLYLINE ) )
            {
                geometryPolygon.put( GeolocItem.PATH_GEOMETRY_COORDINATES, polygonLonLoat );
            }

        geoPolygon.setGeometry( geometryPolygon );
        geoPolygon.setTypegeometry( strTypeGeometry );

        Coordonnee coord = new Coordonnee( );
        coord.setAdresse( "" );
        coord.setCoordonneeX( 0.0 );
        coord.setCoordonneeY( 0.0 );
        coord.setGeoJson( geoPolygon.toJSON( ) );
        coord.setDataLayer( datalayer );

        return CoordonneeHome.create( coord );
    }

    /**
     * Load the map
     *
     * @param request
     *            The Http request
     * @return the jsp URL to display the form to manage coordonnees
     */
    @Action( value = ACTION_LOAD_MAP, securityTokenDisabled = true )
    public XPage doLoadMap( HttpServletRequest request )
    {
        _idMap = Integer.parseInt( request.getParameter( PARAMETER_ID_MAP ) );
        // addInfo( INFO_COORDONNEE_REMOVED, getLocale( request ) );

        return redirectView( request, VIEW_MANAGE_COORDONNEES );
    }
}
