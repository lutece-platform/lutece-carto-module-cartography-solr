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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * The values of the markers in the popup of an object
 */
public class CartographyServicePopupTest
{
    private static final String POPUP = "<b class=\"title\">[type_text]</b> [comment_text]";

    @Test
    public void testMarkersAreReplaced( )
    {
        assertEquals( "<b class=\"title\">Pot holes</b> $1 \\ done",
                CartographyService.replaceMarker( POPUP, Map.of( "type_text", "Pot holes", "comment_text", "$1 \\ done" ) ) );
    }

    @Test
    public void testMarkerWithoutValue( )
    {
        assertEquals( "<b class=\"title\"> </b>  ", CartographyService.replaceMarker( POPUP, Map.of( ) ) );
    }

    @Test
    public void testValuesAreEscaped( )
    {
        assertEquals( "<b class=\"title\">&lt;i&gt;a&lt;/i&gt;</b> &quot;b&quot; &amp; c",
                CartographyService.replaceMarker( POPUP, Map.of( "type_text", "<i>a</i>", "comment_text", "\"b\" & c" ) ) );
    }

    @Test
    public void testTextWithoutMarker( )
    {
        assertEquals( "<p>text</p>", CartographyService.replaceMarker( "<p>text</p>", Map.of( ) ) );
    }
}
