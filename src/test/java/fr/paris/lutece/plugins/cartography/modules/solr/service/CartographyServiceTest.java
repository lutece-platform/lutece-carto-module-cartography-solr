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
package fr.paris.lutece.plugins.cartography.modules.solr.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.carto.business.DataLayer;
import fr.paris.lutece.plugins.carto.business.DataLayerHome;
import fr.paris.lutece.plugins.carto.business.DataLayerMapTemplate;
import fr.paris.lutece.plugins.carto.business.DataLayerMapTemplateHome;
import fr.paris.lutece.plugins.carto.business.DataLayerType;
import fr.paris.lutece.plugins.carto.business.DataLayerTypeHome;
import fr.paris.lutece.plugins.carto.business.GeometryType;
import fr.paris.lutece.test.LuteceTestCase;

/**
 * A data layer is editable by the users only if its type is editable on a map
 */
public class CartographyServiceTest extends LuteceTestCase
{
    @Test
    public void testIsEditable( )
    {
        assertTrue( CartographyService.isEditable( createLayer( Boolean.TRUE ) ) );
        assertFalse( CartographyService.isEditable( createLayer( Boolean.FALSE ) ) );
        assertFalse( CartographyService.isEditable( createLayer( null ) ), "layer without a map" );
    }

    private static DataLayer createLayer( Boolean bEditable )
    {
        GeometryType geometryType = new GeometryType( );
        geometryType.setId( 1 );
        DataLayer dataLayer = new DataLayer( );
        dataLayer.setTitle( "test" );
        dataLayer.setSolrTag( "test" );
        dataLayer.setGeometryType( geometryType );
        dataLayer.setSource( "SOLR" );
        DataLayerHome.create( dataLayer );

        if ( bEditable != null )
        {
            DataLayerType type = new DataLayerType( );
            type.setTitle( "test" );
            type.setEditable( bEditable );
            DataLayerTypeHome.create( type );

            DataLayerMapTemplate mapLayer = new DataLayerMapTemplate( );
            mapLayer.setIdMapTemplate( 1 );
            mapLayer.setIdDataLayer( dataLayer.getId( ) );
            mapLayer.setLayerType( type.getId( ) );
            DataLayerMapTemplateHome.create( mapLayer );
        }

        return dataLayer;
    }
}
