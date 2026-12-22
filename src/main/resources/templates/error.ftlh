<#-- Spring prikazuje ovu stranicu za nepoznatu adresu (404), zabranjen zahtjev (403) i grešku servera (500). -->
<#import "dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Greška">
<h1>Greška ${status!}</h1>
<p class="obavijest greska" role="alert"><#if (status!500) == 404>Stranica ne postoji.<#elseif (status!500) == 403>Zahtjev nije dozvoljen.<#elseif (status!500) lt 500>Zahtjev nije ispravan.<#else>Došlo je do greške na serveru. Pokušajte ponovo.</#if></p>
<p><a class="dugme" href="/">Nazad na početnu</a></p>
</@o.stranica>
