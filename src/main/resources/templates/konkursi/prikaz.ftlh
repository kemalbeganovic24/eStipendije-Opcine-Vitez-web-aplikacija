<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov=konkurs.naziv>
<p class="nazad"><a href="/konkursi">Konkursi</a></p>
<header class="naslov">
  <div>
    <h1>${konkurs.naziv}</h1>
    <@o.status s=konkurs.status/>
  </div>
  <#if mozePrijaviti><a class="dugme glavno" href="/prijave/nova?konkurs=${konkurs.id}">Prijavi se</a></#if>
  <#if mozeMijenjati>
    <div class="radnje">
      <a class="dugme" href="/konkursi/${konkurs.id}/uredi">Uredi</a>
      <@o.obrisi adresa="/konkursi/${konkurs.id}" pitanje="Obrisati ovaj konkurs?" klasa=""/>
    </div>
  </#if>
</header>

<section class="kartica">
  <#if konkurs.opis??><p class="opis">${konkurs.opis}</p></#if>
  <dl>
    <div><dt>Akademska godina</dt><dd>${konkurs.akademskaGodina}</dd></div>
    <div><dt>Ukupni budžet</dt><dd>${prikaz.novac(konkurs.ukupanBudzet)}</dd></div>
    <div><dt>Broj stipendija</dt><dd>${konkurs.brojStipendija}</dd></div>
    <div><dt>Prijave od</dt><dd>${prikaz.vrijeme(konkurs.datumOd)}</dd></div>
    <div><dt>Prijave do</dt><dd>${prikaz.vrijeme(konkurs.datumDo)}</dd></div>
    <div><dt>Rok za dopunu</dt><dd>${prikaz.vrijeme(konkurs.rokDopune!"")}</dd></div>
    <div><dt>Rok za žalbe</dt><dd>${prikaz.vrijeme(konkurs.rokZalbi!"")}</dd></div>
  </dl>
</section>
<#include "../kategorije/tabela.ftlh">
<#if mozeMijenjati>
  <p class="tiho">Kriterije, komisiju i otvaranje konkursa uređujete u desktop aplikaciji.</p>
</#if>
</@o.stranica>
