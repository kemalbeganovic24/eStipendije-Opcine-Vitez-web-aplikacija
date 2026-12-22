<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Konkursi">
<header class="naslov">
  <h1>Konkursi</h1>
  <#if korisnik.uloga == "ADMIN"><a class="dugme glavno" href="/konkursi/novi">Novi konkurs</a></#if>
</header>

<#-- Pretraga koristi GET, pa se rezultat može sačuvati kao link. -->
<form class="filter" method="get" action="/konkursi">
  <label>Pretraga <input type="search" name="pojam" value="${pojam}" placeholder="Naziv ili akademska godina"></label>
  <label>Status
    <select name="status">
      <option value="">Svi</option>
      <@o.opcije lista=statusi izabrano=status/>
    </select>
  </label>
  <button class="dugme">Traži</button>
</form>

<#if !konkursi?has_content>
  <p class="kartica tiho">Nema konkursa za odabrane uslove.</p>
<#else>
  <div class="tabela">
    <table>
      <thead><tr><th>Naziv</th><th>Godina</th><th>Prijave do</th><th class="broj">Stipendija</th><th>Status</th></tr></thead>
      <tbody>
        <#list konkursi as k>
          <tr>
            <td><a href="/konkursi/${k.id}">${k.naziv}</a></td>
            <td>${k.akademskaGodina}</td>
            <td>${prikaz.vrijeme(k.datumDo)}</td>
            <td class="broj">${k.brojStipendija}</td>
            <td><@o.status s=k.status/></td>
          </tr>
        </#list>
      </tbody>
    </table>
  </div>
</#if>
</@o.stranica>
