<#-- Član domaćinstva; kad član postoji, ispod su i njegova primanja. -->
<#import "../dijelovi/okvir.ftlh" as o>
<#assign naslov = clan???then("Član domaćinstva", "Novi član domaćinstva")>
<@o.stranica naslov=naslov>
<p class="nazad"><a href="/prijave/${prijavaId}">Prijava</a></p>
<h1>${naslov}</h1>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="<#if clan??>/clanovi/${clan.id}?_method=PUT<#else>/prijave/${prijavaId}/clanovi</#if>">
  <#if (clan.jePodnosilac)!false>
    <p class="siroko"><strong>${clan.imePrezime}</strong> (podnosilac prijave)</p>
  <#else>
    <label class="siroko">Ime i prezime <input name="imePrezime" value="${unos.imePrezime!}" maxlength="200" required></label>
    <label>Srodstvo
      <select name="srodstvo" required><option value="">Odaberite</option><@o.opcije lista=srodstva izabrano=unos.srodstvo!/></select>
    </label>
    <label>Godina rođenja <input type="number" name="godinaRodjenja" value="${unos.godinaRodjenja!}" min="1900" max="${.now?string('yyyy')}" required></label>
  </#if>
  <label>Status
    <select name="statusClana" required><option value="">Odaberite</option><@o.opcije lista=statusiClana izabrano=unos.statusClana!/></select>
  </label>
  <div class="radnje siroko">
    <button class="dugme glavno">Sačuvaj</button>
    <a class="dugme" href="/prijave/${prijavaId}">Nazad na prijavu</a>
  </div>
</form>

<#if clan??>
  <section class="odjeljak">
    <h2>Mjesečna primanja</h2>
    <#if !primanja?has_content><p class="tiho">Nema unesenih primanja.</p><#else>
      <div class="tabela primanja">
        <table>
          <thead><tr><th>Vrsta</th><th>Opis</th><th class="broj">Iznos</th><th></th></tr></thead>
          <tbody>
            <#list primanja as p>
              <tr>
                <td>${p.vrstaPrimanja.naziv}</td>
                <td>${p.opis!"–"}</td>
                <td class="broj">${prikaz.novac(p.mjesecniIznos)}</td>
                <td><div class="radnje"><@o.obrisi adresa="/clanovi/${clan.id}/primanja/${p.id}" pitanje="Obrisati primanje?"/></div></td>
              </tr>
            </#list>
          </tbody>
        </table>
      </div>
    </#if>
    <form class="filter" method="post" action="/clanovi/${clan.id}/primanja">
      <label>Vrsta <select name="vrstaPrimanja" required><@o.opcije lista=vrstePrimanja/></select></label>
      <label>Iznos (KM) <input name="mjesecniIznos" inputmode="decimal" required></label>
      <label>Opis (neobavezno) <input name="opis" maxlength="255"></label>
      <button class="dugme">Dodaj primanje</button>
    </form>
  </section>
</#if>
</@o.stranica>
