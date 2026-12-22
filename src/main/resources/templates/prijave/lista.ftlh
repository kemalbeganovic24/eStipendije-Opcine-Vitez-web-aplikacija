<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Prijave">
<#assign student = korisnik.uloga == "STUDENT">
<h1><#if student>Moje prijave<#elseif korisnik.uloga == "KOMISIJA">Dodijeljene prijave<#else>Prijave</#if></h1>
<form class="filter" method="get" action="/prijave">
  <label>Pretraga <input type="search" name="pojam" value="${pojam}" placeholder="Protokol, student ili konkurs"></label>
  <label>Status
    <select name="status"><option value="">Svi</option><@o.opcije lista=statusi izabrano=status/></select>
  </label>
  <button class="dugme">Traži</button>
</form>
<#if !prijave?has_content>
  <p class="kartica tiho">Nema prijava. <#if student>Otvorite <a href="/konkursi?status=OTVOREN">otvorene konkurse</a> i prijavite se.</#if></p>
<#else>
  <div class="tabela">
    <table>
      <thead><tr><th>Protokol</th><#if !student><th>Student</th></#if><th>Konkurs</th><th>Zaprimljena</th><th>Status</th></tr></thead>
      <tbody>
        <#list prijave as p>
          <tr>
            <td><a href="/prijave/${p.id}">${p.brojProtokola!"Nacrt"}</a></td>
            <#if !student><td>${p.student}</td></#if>
            <td>${p.konkurs}<br><span class="tiho">${p.kategorija}</span></td>
            <td>${prikaz.vrijeme(p.vrijemeZaprimanja!"")}</td>
            <td><@o.status s=p.status/></td>
          </tr>
        </#list>
      </tbody>
    </table>
  </div>
</#if>
</@o.stranica>
