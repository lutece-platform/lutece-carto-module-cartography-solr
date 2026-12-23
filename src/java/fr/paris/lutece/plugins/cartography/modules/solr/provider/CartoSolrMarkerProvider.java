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
package fr.paris.lutece.plugins.cartography.modules.solr.provider;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.spi.CDI;
import jakarta.servlet.http.HttpServletRequest;

import org.apache.solr.client.solrj.SolrClient;
import org.apache.solr.client.solrj.SolrQuery;
import org.apache.solr.client.solrj.SolrRequest.METHOD;
import org.apache.solr.client.solrj.SolrServerException;
import org.apache.solr.client.solrj.response.FacetField;
import org.apache.solr.common.SolrDocument;
import org.apache.solr.common.SolrException;

import fr.paris.lutece.plugins.carto.provider.IMarkerProvider;
import fr.paris.lutece.plugins.carto.provider.InfoMarker;
import fr.paris.lutece.plugins.cartography.modules.solr.service.CartographyService;
import fr.paris.lutece.plugins.search.solr.business.SolrFacetedResult;
import fr.paris.lutece.plugins.search.solr.business.SolrSearchEngine;
import fr.paris.lutece.plugins.search.solr.business.SolrSearchResult;
import fr.paris.lutece.plugins.search.solr.business.SolrServerService;
import fr.paris.lutece.plugins.search.solr.business.field.Field;
import fr.paris.lutece.plugins.search.solr.business.field.SolrFieldManager;
import fr.paris.lutece.plugins.search.solr.indexer.SolrItem;
import fr.paris.lutece.plugins.search.solr.service.SolrSearchAppConfService;
import fr.paris.lutece.portal.service.search.SearchItem;
import fr.paris.lutece.portal.service.util.AppLogService;

@ApplicationScoped
public class CartoSolrMarkerProvider implements IMarkerProvider
{
    // Unit separator: a character that the name of a site cannot contain
    private static final String UID_SEPARATOR = String.valueOf( (char) 0x1F );

    @Override
    public String getId( )
    {
        // TODO Auto-generated method stub
        return "1";
    }

    @Override
    public String getTitleI18nKey( )
    {
        // TODO Auto-generated method stub
        return "Signets SOLR";
    }

    @Override
    public Collection<InfoMarker> provideMarkerDescriptions( String solrTag, HttpServletRequest request )
    {

        List<InfoMarker> listMarkers = new ArrayList<>( );

        SolrSearchEngine engine = SolrSearchEngine.getInstance( );

        SolrFacetedResult facetedResult = engine.getFacetedSearchResults( CartographyService.PARAMETER_SOLR_GEOJSON + ":" + solrTag, new String [ ] {
                CartographyService.PARAMETER_SOLR_GEOJSON
        }, "uid", "asc", 10, 1, 100, false );
        List<SolrSearchResult> listResults = facetedResult.getSolrSearchResults( );
        List<FacetField> lstfield = facetedResult.getFacetFields( );

        for ( FacetField facet : lstfield )
        {
            InfoMarker notifyGruMarkerEntry = new InfoMarker( facet.getName( ) );
            notifyGruMarkerEntry.setDescription( facet.getName( ) );
            listMarkers.add( notifyGruMarkerEntry );
        }

        for ( SolrSearchResult result : listResults )
        {
            result.getDynamicFields( );

            Map<String, Object> dynamicFields = result.getDynamicFields( );

            for ( Entry<String, Object> entry : dynamicFields.entrySet( ) )
            {
                if ( entry.getKey( ).endsWith( SolrItem.DYNAMIC_TEXT_FIELD_SUFFIX ) )
                {

                    boolean isMarkerPresent = false;
                    for ( InfoMarker marker : listMarkers )
                    {
                        if ( marker.getDescription( ).equals( entry.getKey( ) ) )
                            isMarkerPresent = true;
                    }
                    if ( !isMarkerPresent )
                    {
                        InfoMarker markerEntry = new InfoMarker( entry.getKey( ) );
                        markerEntry.setDescription( entry.getKey( ) );
                        listMarkers.add( markerEntry );
                    }
                }

            }
        }

        return listMarkers;
    }

    @Override
    public Collection<InfoMarker> provideMarkerValues( String solrTag, String uid )
    {
        List<InfoMarker> listMarkers = new ArrayList<>( );

        SolrSearchEngine engine = SolrSearchEngine.getInstance( );

        SolrFacetedResult facetedResult = engine.getFacetedSearchResults( CartographyService.PARAMETER_SOLR_GEOJSON + ":" + solrTag + "+AND+uid:" + uid,
                new String [ ] {
                        SolrSearchAppConfService.loadConfiguration( null ).getFieldList( )
                }, null, "uid", "asc", 100, 1, 100, false );
        List<SolrSearchResult> listResults = facetedResult.getSolrSearchResults( );
        List<FacetField> lstfield = facetedResult.getFacetFields( );

        Map<String, Field> mapFields = SolrFieldManager.getFacetList( );
        mapFields.get( "uid" );

        for ( FacetField facet : lstfield )
        {
            InfoMarker notifyGruMarkerEntry = new InfoMarker( facet.getName( ) );
            notifyGruMarkerEntry.setValue( facet.getValues( ).get( 0 ).getName( ) );
            listMarkers.add( notifyGruMarkerEntry );
        }

        return listMarkers;
    }

    @Override
    public Map<String, String> valueMarker( String marker, String solrTag, String uid )
    {
        return findMarkerValues( List.of( uid ) ).getOrDefault( uid, Collections.emptyMap( ) );
    }

    /**
     * Gives the values of the markers of several objects, with a single Solr request
     * 
     * @param listUids
     *            the uids of the objects in the index
     * @return the values by marker name, by uid. An object that is not found is absent
     */
    public static Map<String, Map<String, String>> findMarkerValues( Collection<String> listUids )
    {
        Map<String, Map<String, String>> mapValues = new HashMap<>( );

        if ( listUids.isEmpty( ) )
        {
            return mapValues;
        }

        // The uid starts with the name of the site, which can contain spaces: a terms query takes it as it is
        SolrQuery query = new SolrQuery( "{!terms f=" + SearchItem.FIELD_UID + " separator='" + UID_SEPARATOR + "'}" + String.join( UID_SEPARATOR, listUids ) );
        query.setFields( SearchItem.FIELD_UID, "*" + SolrItem.DYNAMIC_TEXT_FIELD_SUFFIX );
        query.setRows( listUids.size( ) );

        try
        {
            SolrClient solrClient = CDI.current( ).select( SolrServerService.class ).get( ).getSolrServer( );

            for ( SolrDocument document : solrClient.query( query, METHOD.POST ).getResults( ) )
            {
                mapValues.put( String.valueOf( document.getFieldValue( SearchItem.FIELD_UID ) ), getTextFields( document ) );
            }
        }
        catch( SolrServerException | IOException | SolrException e )
        {
            AppLogService.error( "Error searching the values of the markers: the popups of the map are displayed without them", e );
        }

        return mapValues;
    }

    /**
     * Gives the values of the text fields of a document
     * 
     * @param document
     *            the document
     * @return the values by field name
     */
    private static Map<String, String> getTextFields( SolrDocument document )
    {
        Map<String, String> mapFields = new HashMap<>( );

        for ( String strField : document.getFieldNames( ) )
        {
            if ( strField.endsWith( SolrItem.DYNAMIC_TEXT_FIELD_SUFFIX ) )
            {
                mapFields.put( strField, document.getFieldValues( strField ).stream( ).map( String::valueOf ).collect( Collectors.joining( ", " ) ) );
            }
        }

        return mapFields;
    }

}
