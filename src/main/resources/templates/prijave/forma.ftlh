<#-- Forma za novu prijavu (POST) i izmjenu nacrta (PUT). -->
<#import "../dijelovi/okvir.ftlh" as o>
<#assign naslov = id???then("Uredi prijavu", "Nova prijava")>
<@o.stranica naslov=naslov>
<h1>${naslov}</h1>
<p class="tiho">${konkurs}</p>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="/prijave<#if id??>/${id}?_method=PUT</#if>">
  <#if !id??><input type="hidden" name="konkursId" value="${konkursId}"></#if>
  <label class="siroko">Kategorija
    <select name="kategorijaId" required>
      <option value="">Odaberite</option>
      <#list kategorije as k>
        <option value="${k.id}"<#if (unos.kategorijaId!) == k.id?c> selected</#if>>${k.naziv}<#if k.minProsjek??> (prosjek najmanje ${prikaz.broj(k.minProsjek)})</#if></option>
      </#list>
    </select>
  </label>
  <h2>Studij</h2>
  <#include "../studenti/studij.ftlh">
  <div class="radnje siroko">
    <button class="dugme glavno">Sačuvaj nacrt</button>
    <a class="dugme" href="<#if id??>/prijave/${id}<#else>/konkursi/${konkursId}</#if>">Odustani</a>
  </div>
</form>
</@o.stranica>
