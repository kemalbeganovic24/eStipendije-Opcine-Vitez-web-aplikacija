<#-- Kategorije na stranici konkursa. Koristi: konkurs, kategorije, mozeMijenjati -->
<section class="odjeljak">
  <header class="naslov">
    <h2>Kategorije</h2>
    <#if mozeMijenjati><a class="dugme malo" href="/konkursi/${konkurs.id}/kategorije/nova">Dodaj kategoriju</a></#if>
  </header>
  <#if !kategorije?has_content>
    <p class="kartica tiho">Konkurs još nema kategorija.</p>
  <#else>
    <div class="tabela">
      <table>
        <thead><tr><th>Naziv</th><th class="broj">Kvota</th><th class="broj">Min. prosjek</th><th>Aktivna</th><#if mozeMijenjati><th></th></#if></tr></thead>
        <tbody>
          <#list kategorije as k>
            <tr>
              <td><strong>${k.naziv}</strong><#if k.opis??><br><span class="tiho">${k.opis}</span></#if></td>
              <td class="broj">${k.kvotaStipendija}</td>
              <td class="broj">${prikaz.broj(k.minProsjek!"")}</td>
              <td><span class="status ${k.aktivna?then('da', '')}">${k.aktivna?then('Da', 'Ne')}</span></td>
              <#if mozeMijenjati>
                <td><div class="radnje">
                  <a class="dugme malo" href="/kategorije/${k.id}/uredi">Uredi</a>
                  <@o.obrisi adresa="/kategorije/${k.id}" pitanje="Obrisati kategoriju?"/>
                </div></td>
              </#if>
            </tr>
          </#list>
        </tbody>
      </table>
    </div>
  </#if>
</section>
