<#-- Dokumenti na stranici prijave. Koristi: prijava, dokumenti, mozeMijenjati -->
<section class="odjeljak" id="dokumenti">
  <header class="naslov"><h2>Dokumenti</h2></header>
  <#if !dokumenti?has_content><p class="kartica tiho">Za ovu prijavu se ne traže dokumenti.</p></#if>
  <#list dokumenti as d>
    <article class="kartica dokument">
      <div>
        <strong>${d.naziv}</strong><#if d.osoba??> – ${d.osoba}</#if>
        <span class="tiho">(${d.obavezan?then('obavezno', 'neobavezno')})</span>
        <#if d.napomena??><p class="tiho">${d.napomena}</p></#if>
      </div>
      <#list d.prilozi as p>
        <div class="prilog">
          <a href="/dokumenti/${p.id}" target="_blank" rel="noopener">${p.originalniNaziv}</a>
          <span class="tiho">${(p.velicinaBajta / 1024)?ceiling} KB</span>
          <@o.status s=p.status/>
          <#if mozeMijenjati><@o.obrisi adresa="/dokumenti/${p.id}" pitanje="Ukloniti dokument?" tekst="Ukloni"/></#if>
          <#if p.napomenaKomisije??><p class="tiho">Komisija: ${p.napomenaKomisije}</p></#if>
        </div>
      </#list>
      <#if mozeMijenjati>
        <form class="prilog" method="post" action="/prijave/${prijava.id}/dokumenti" enctype="multipart/form-data">
          <input type="hidden" name="zahtjevId" value="${d.zahtjevId}">
          <input type="hidden" name="clanId" value="${d.clanId!}">
          <input type="file" name="datoteka" accept="application/pdf,.pdf" aria-label="PDF: ${d.naziv}" required>
          <button class="dugme malo">Priloži</button>
        </form>
      </#if>
    </article>
  </#list>
</section>
