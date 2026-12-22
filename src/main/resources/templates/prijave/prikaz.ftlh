<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Prijava">
<p class="nazad"><a href="/prijave">Prijave</a></p>
<header class="naslov">
  <div>
    <h1>${prijava.brojProtokola!"Nacrt prijave"}</h1>
    <@o.status s=prijava.status/>
  </div>
  <#if mozeMijenjati>
    <div class="radnje">
      <a class="dugme" href="/prijave/${prijava.id}/uredi">Uredi</a>
      <@o.obrisi adresa="/prijave/${prijava.id}" pitanje="Obrisati nacrt prijave?" klasa=""/>
    </div>
  </#if>
</header>
<#if prijava.status == "DRAFT">
  <p class="obavijest info"><#if prijava.konkursOtvoren>Prijava još nije podnesena. Rok je ${prikaz.vrijeme(prijava.rok)}<#else>Rok za prijavu je istekao, pa se nacrt više ne može podnijeti.</#if></p>
</#if>

<section class="kartica">
  <dl>
    <div><dt>Student</dt><dd>${prijava.student}</dd></div>
    <div><dt>Konkurs</dt><dd><a href="/konkursi/${prijava.konkursId}">${prijava.konkurs}</a></dd></div>
    <div><dt>Kategorija</dt><dd>${prijava.kategorija}</dd></div>
    <div><dt>Zaprimljena</dt><dd>${prikaz.vrijeme(prijava.vrijemeZaprimanja!"")}</dd></div>
    <div><dt>Univerzitet</dt><dd>${prijava.univerzitetSnapshot!"–"}</dd></div>
    <div><dt>Fakultet</dt><dd>${prijava.fakultetSnapshot!"–"}</dd></div>
    <div><dt>Smjer</dt><dd>${prijava.smjerSnapshot!"–"}</dd></div>
    <div><dt>Ciklus i godina</dt><dd>${(prijava.ciklusStudijaSnapshot.naziv)!"–"}, ${prijava.godinaStudijaSnapshot!"–"}. godina</dd></div>
    <div><dt>Prosjek ocjena</dt><dd>${prikaz.broj(prijava.prosjekOcjenaSnapshot!"")}</dd></div>
  </dl>
</section>

<section class="odjeljak">
  <header class="naslov">
    <h2>Domaćinstvo</h2>
    <#if mozeMijenjati><a class="dugme malo" href="/prijave/${prijava.id}/clanovi/novi">Dodaj člana</a></#if>
  </header>
  <div class="tabela">
    <table>
      <thead><tr><th>Ime i prezime</th><th>Srodstvo</th><th>Rođen/a</th><th>Status</th><th class="broj">Primanja</th><#if mozeMijenjati><th></th></#if></tr></thead>
      <tbody>
        <#list clanovi as c>
          <tr>
            <td><strong>${c.imePrezime}</strong></td>
            <td>${c.srodstvo.naziv}</td>
            <td>${c.godinaRodjenja}.</td>
            <td>${c.statusClana.naziv}</td>
            <td class="broj">${prikaz.novac(c.primanja)}</td>
            <#if mozeMijenjati>
              <td><div class="radnje">
                <a class="dugme malo" href="/clanovi/${c.id}/uredi">Uredi</a>
                <#if !c.jePodnosilac><@o.obrisi adresa="/clanovi/${c.id}" pitanje="Obrisati člana domaćinstva?"/></#if>
              </div></td>
            </#if>
          </tr>
        </#list>
      </tbody>
    </table>
  </div>
  <p class="tiho">Mjesečni prihod po članu: <strong>${prikaz.novac(prihodPoClanu)}</strong></p>
</section>
<#include "../dokumenti/lista.ftlh">

<#if mozeMijenjati>
  <section class="kartica odjeljak">
    <h2>Podnošenje prijave</h2>
    <#if nedostaje?has_content>
      <p>Prije podnošenja:</p>
      <ul><#list nedostaje as n><li>${n}</li></#list></ul>
    <#else>
      <p>Prijava je spremna. Nakon podnošenja se više ne može mijenjati.</p>
      <form method="post" action="/prijave/${prijava.id}/podnesi?_method=PUT" data-potvrda="Podnijeti prijavu? Nakon toga je ne možete mijenjati."><button class="dugme glavno">Podnesi prijavu</button></form>
    </#if>
  </section>
</#if>
</@o.stranica>
