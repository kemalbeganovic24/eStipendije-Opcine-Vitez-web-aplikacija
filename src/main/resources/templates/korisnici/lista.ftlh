<#import "../dijelovi/okvir.ftlh" as o>
<@o.stranica naslov="Korisnici">
<header class="naslov">
  <h1>Korisnici</h1>
  <a class="dugme glavno" href="/korisnici/novi">Novi korisnik</a>
</header>
<form class="filter" method="get" action="/korisnici">
  <label>Pretraga <input type="search" name="pojam" value="${pojam}" placeholder="Ime, korisničko ime ili e-mail"></label>
  <label>Uloga
    <select name="uloga">
      <option value="">Sve</option>
      <@o.opcije lista=uloge izabrano=uloga/>
    </select>
  </label>
  <button class="dugme">Traži</button>
</form>
<#if !korisnici?has_content>
  <p class="kartica tiho">Nema korisnika za odabrane uslove.</p>
<#else>
  <div class="tabela">
    <table>
      <thead><tr><th>Ime i prezime</th><th>Korisničko ime</th><th>Uloga</th><th>Zadnja prijava</th><th>Aktivan</th><th></th></tr></thead>
      <tbody>
        <#list korisnici as k>
          <tr>
            <td><strong>${k.punoIme}</strong><br><span class="tiho">${k.email}</span></td>
            <td>${k.korisnickoIme}</td>
            <td>${k.uloga.naziv}</td>
            <td>${prikaz.vrijeme(k.zadnjaPrijavaAt!"")}</td>
            <td><span class="status ${k.aktivan?then('da', '')}">${k.aktivan?then('Da', 'Ne')}</span></td>
            <td><div class="radnje">
              <a class="dugme malo" href="/korisnici/${k.id}/uredi">Uredi</a>
              <#if k.aktivan && k.id != korisnik.id>
                <@o.obrisi adresa="/korisnici/${k.id}" pitanje="Deaktivirati ovaj račun?" tekst="Deaktiviraj"/>
              </#if>
            </div></td>
          </tr>
        </#list>
      </tbody>
    </table>
  </div>
</#if>
</@o.stranica>
