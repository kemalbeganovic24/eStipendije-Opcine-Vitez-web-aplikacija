<#-- Forma za novi službeni račun (POST) i izmjenu računa (PUT). -->
<#import "../dijelovi/okvir.ftlh" as o>
<#assign naslov = racun???then("Uredi korisnika", "Novi korisnik")>
<@o.stranica naslov=naslov>
<h1>${naslov}</h1>
<@o.greskaForme/>
<form class="kartica forma" method="post" action="/korisnici<#if racun??>/${racun.id}?_method=PUT</#if>">
  <label>Ime <input name="ime" value="${unos.ime!}" maxlength="100" required></label>
  <label>Prezime <input name="prezime" value="${unos.prezime!}" maxlength="100" required></label>
  <label class="siroko">E-mail <input type="email" name="email" value="${unos.email!}" maxlength="254" required></label>
  <#if racun??>
    <p class="siroko tiho">Korisničko ime: <strong>${racun.korisnickoIme}</strong>, uloga: <strong>${racun.uloga.naziv}</strong></p>
  <#else>
    <label>Korisničko ime <input name="korisnickoIme" value="${unos.korisnickoIme!}" minlength="3" maxlength="100" autocomplete="off" required></label>
    <label>Uloga
      <select name="uloga" required><@o.opcije lista=sluzbeneUloge izabrano=unos.uloga!/></select>
    </label>
  </#if>
  <label class="siroko"><#if racun??>Nova lozinka (ostavi prazno ako se ne mijenja)<#else>Lozinka (najmanje 8 znakova)</#if>
    <input type="password" name="lozinka" minlength="8" autocomplete="new-password"<#if !racun??> required</#if>>
  </label>
  <#if racun??>
    <label class="kvacica siroko"><input type="checkbox" name="aktivan" value="da"<#if (unos.aktivan!) == "da"> checked</#if>> Aktivan račun</label>
  </#if>
  <div class="radnje siroko">
    <button class="dugme glavno">Sačuvaj</button>
    <a class="dugme" href="/korisnici">Odustani</a>
  </div>
</form>
</@o.stranica>
